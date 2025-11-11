<#
PowerShell helper to run the FileMaker JDBC sample.

Usage:
  # Run using the system-scoped local jar (no install to local repo):
  .\scripts\install-and-run.ps1
  mvn will be invoked with -DuseLocalJar=true

  # Install the jar into the local Maven repository and build normally:
  .\scripts\install-and-run.ps1 -InstallToLocalRepo

Place fmjdbc.jar into ./lib/fmjdbc.jar before running.
#>
param(
    [switch]$InstallToLocalRepo
)

$base = Split-Path -Path $PSScriptRoot -Parent
$libJar = Join-Path $base "lib\fmjdbc.jar"

if (!(Test-Path $libJar)) {
    Write-Error "Driver not found: $libJar`nPlease place fmjdbc.jar into the project's src/resources directory and retry."
    exit 1
}

if ($InstallToLocalRepo) {
    Write-Output "Installing fmjdbc.jar into local Maven repo..."
    mvn install:install-file -Dfile="$libJar" -DgroupId=com.filemaker -DartifactId=fmjdbc -Dversion=1.0 -Dpackaging=jar
    if ($LASTEXITCODE -ne 0) { Write-Error "mvn install failed (exit $LASTEXITCODE)"; exit $LASTEXITCODE }

    Write-Output "Building project with installed dependency..."
    mvn package
    exit $LASTEXITCODE
} else {
    Write-Output "Building project using system-scoped local jar (profile 'use-local-jar')..."
    mvn -DuseLocalJar=true package
    if ($LASTEXITCODE -ne 0) { Write-Error "mvn package failed (exit $LASTEXITCODE)"; exit $LASTEXITCODE }

    Write-Output "Run the sample (PowerShell):"
    Write-Output "java -cp ""lib\fmjdbc.jar;target\classes"" com.example.filemaker.Main"
}
