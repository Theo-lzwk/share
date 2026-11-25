param(
    [Parameter(Mandatory)] [string]$AndroidJar,
    [Parameter(Mandatory)] [string]$R8Jar,
    [string]$LibraryDirectory,
    [string]$GradleCache = "$env:USERPROFILE/.gradle/caches/modules-2/files-2.1"
)
$ErrorActionPreference = 'Stop'
$project = Split-Path $PSScriptRoot
$source = Join-Path $project adaptive
$decoded = Join-Path $project decoded/share_full
$work = Join-Path $decoded ("build/adaptive/compile-" + [guid]::NewGuid().ToString("N"))
$classes = New-Item -Force -ItemType Directory "$work/classes"
$dex = New-Item -Force -ItemType Directory "$work/dex"
if (!$LibraryDirectory) {
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    $LibraryDirectory = (New-Item -ItemType Directory "$work/libraries").FullName
    $dependencies = @(
        'androidx.window/window/1.3.0/window-1.3.0.aar',
        'androidx.window.extensions.core/core/1.0.0/core-1.0.0.aar',
        'androidx.core/core/1.18.0/core-1.18.0.aar',
        'androidx.collection/collection-jvm/1.5.0/collection-jvm-1.5.0.jar',
        'androidx.annotation/annotation-jvm/1.9.1/annotation-jvm-1.9.1.jar',
        'org.jetbrains.kotlin/kotlin-stdlib/2.2.10/kotlin-stdlib-2.2.10.jar',
        'org.jetbrains.kotlinx/kotlinx-coroutines-android/1.10.2/kotlinx-coroutines-android-1.10.2.jar',
        'org.jetbrains.kotlinx/kotlinx-coroutines-core-jvm/1.10.2/kotlinx-coroutines-core-jvm-1.10.2.jar'
    )
    foreach ($dep in $dependencies) {
        $dir = Join-Path $GradleCache (Split-Path $dep)
        $file = Get-ChildItem $dir -Recurse -File -Filter (Split-Path $dep -Leaf) | Select-Object -First 1
        if (!$file) { throw "Missing Gradle artifact $dep" }
        if ($file.Extension -eq '.aar') {
            $archive = [IO.Compression.ZipFile]::OpenRead($file.FullName)
            try {
                [IO.Compression.ZipFileExtensions]::ExtractToFile($archive.GetEntry('classes.jar'), "$LibraryDirectory/$($file.BaseName).jar")
            } finally { $archive.Dispose() }
        } else { Copy-Item $file.FullName $LibraryDirectory }
    }
}
$libs = (Get-ChildItem $LibraryDirectory -Filter *.jar).FullName
$javaBin = Join-Path $env:JAVA_HOME bin
# Core uses its private ID constants as View tag keys. Allocate a namespace outside Share's 0x7f table.
$coreJar = (Get-ChildItem $LibraryDirectory -Filter "core-1.18.0.jar").FullName
$fields = & "$javaBin/javap" -c -private -classpath $coreJar androidx.core.view.ViewCompat
$names = [regex]::Matches(($fields -join "`n"), 'androidx/core/R\$id\.([a-zA-Z0-9_]+):I') | ForEach-Object { $_.Groups[1].Value } | Sort-Object -Unique
$next = 0x7e010000
$keys = foreach ($name in $names) { "public static final int $name = $next;" ; $next++ }
[IO.File]::WriteAllText("$work/R.java", "package androidx.core; public final class R {public static class id {" + ($keys -join "`n") + "}}")
& "$javaBin/javac" "$work/R.java" --release 8 -encoding UTF-8 -cp ((@($AndroidJar) + $libs) -join [IO.Path]::PathSeparator) -d $classes.FullName (Get-ChildItem $source -Filter *.java).FullName
if ($LASTEXITCODE) { exit $LASTEXITCODE }
& "$javaBin/jar" cf "$work/patch.jar" -C $classes.FullName .
if ($LASTEXITCODE) { exit $LASTEXITCODE }
& "$javaBin/java" -cp $R8Jar com.android.tools.r8.R8 --release --min-api 21 --lib $AndroidJar --pg-conf "$source/r8.pro" --output $dex.FullName "$work/patch.jar" @libs
if ($LASTEXITCODE) { exit $LASTEXITCODE }
& "$javaBin/java" -cp ((@("$work/patch.jar", $AndroidJar) + $libs) -join [IO.Path]::PathSeparator) "$PSScriptRoot/FoldWindowChecks.java"
if ($LASTEXITCODE) { exit $LASTEXITCODE }
Copy-Item "$dex/classes.dex" "$decoded/classes4.dex" -Force
