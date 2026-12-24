param(
    [switch]$H2
)

$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$jdk = Get-ChildItem "$env:USERPROFILE\.tools\jdk17" -Directory -ErrorAction SilentlyContinue | Select-Object -First 1
if ($jdk) {
    $env:JAVA_HOME = $jdk.FullName
    $env:PATH = "$($jdk.FullName)\bin;$env:PATH"
}
$mvnBin = "$env:USERPROFILE\.tools\apache-maven-3.9.9\bin"
if (Test-Path $mvnBin) {
    $env:PATH = "$mvnBin;$env:PATH"
}

$services = @("exam-service", "session-service", "grading-service", "proctoring-service")
foreach ($svc in $services) {
    $jar = Get-ChildItem "$root\$svc\target\$svc-*.jar" -ErrorAction SilentlyContinue | Where-Object { $_.Name -notlike "*.original" } | Select-Object -First 1
    if (-not $jar) {
        Push-Location $root
        mvn -q package -DskipTests
        Pop-Location
        $jar = Get-ChildItem "$root\$svc\target\$svc-*.jar" | Where-Object { $_.Name -notlike "*.original" } | Select-Object -First 1
    }
    $argsList = @("-jar", "`"$($jar.FullName)`"")
    if ($H2) {
        $argsList += "--spring.profiles.active=h2"
    }
    Start-Process -FilePath "java" -ArgumentList $argsList -WindowStyle Normal
}
Write-Output "Started all 4 Quizawy services. Open http://localhost:8081"
