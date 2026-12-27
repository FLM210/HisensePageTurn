[CmdletBinding()]
param(
    [string]$Jdk = $env:JAVA_HOME,
    [string]$Platform = "$env:ANDROID_HOME\platforms\android-30",
    [string]$BuildTools = "$env:ANDROID_HOME\build-tools\34.0.0",
    [switch]$TestSign
)
$ErrorActionPreference = 'Stop'
function Invoke-BuildTool([string]$exe, [string[]]$arguments) {
    & $exe @arguments
    if ($LASTEXITCODE -ne 0) { throw "$exe failed with exit code $LASTEXITCODE" }
}
if (!$Jdk) { throw 'Set JAVA_HOME or pass -Jdk. See BUILD.md.' }
$bin = Join-Path (Resolve-Path -LiteralPath $Jdk).Path 'bin'
$bt = (Resolve-Path -LiteralPath $BuildTools).Path
$android = (Resolve-Path -LiteralPath (Join-Path $Platform 'android.jar')).Path
$out = Join-Path $PSScriptRoot ('build\' + [guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path "$out\classes" | Out-Null
Push-Location -LiteralPath $PSScriptRoot
try {
    Invoke-BuildTool "$bt\aapt.exe" @('package','-f','-M','AndroidManifest.xml','-S','res','-I',$android,'-F',"$out\raw.apk")
    Invoke-BuildTool "$bin\javac.exe" @('-encoding','UTF-8','-source','8','-target','8','-bootclasspath',"$android;$bt\core-lambda-stubs.jar",'-d',"$out\classes",'src/Main.java','src/Turn.java','src/Apps.java')
    Invoke-BuildTool "$bin\jar.exe" @('cf',"$out\app.jar",'-C',"$out\classes",'.')
    Invoke-BuildTool "$bin\java.exe" @('-cp',"$bt\lib\d8.jar",'com.android.tools.r8.D8','--min-api','30','--lib',$android,'--output',$out,"$out\app.jar")
    Set-Location -LiteralPath $out
    Invoke-BuildTool "$bt\aapt.exe" @('add','raw.apk','classes.dex')
    Invoke-BuildTool "$bt\zipalign.exe" @('-f','4','raw.apk','unsigned.apk')
    Invoke-BuildTool "$bt\zipalign.exe" @('-c','4','unsigned.apk')
    $result = 'unsigned.apk'
    if ($TestSign) {
        $ks = Join-Path $out 'temporary.p12'
        $var = 'TEST_SIGN_' + [guid]::NewGuid().ToString('N')
        try {
            [Environment]::SetEnvironmentVariable($var,[guid]::NewGuid().ToString('N'),'Process')
            Invoke-BuildTool "$bin\keytool.exe" @('-genkeypair','-keystore',$ks,'-storetype','PKCS12','-storepass:env',$var,'-alias','test','-dname','CN=Local Test','-keyalg','RSA','-keysize','3072','-validity','30')
            Invoke-BuildTool "$bin\java.exe" @('-jar',"$bt\lib\apksigner.jar",'sign','--ks',$ks,'--ks-pass',"env:$var",'--out','test.apk','unsigned.apk')
            Invoke-BuildTool "$bin\java.exe" @('-jar',"$bt\lib\apksigner.jar",'verify','--verbose','test.apk')
            $result = 'test.apk'
        } finally {
            [Environment]::SetEnvironmentVariable($var,$null,'Process')
            if (Test-Path -LiteralPath $ks) { Remove-Item -LiteralPath $ks }
        }
    }
    Write-Output "Output: $out\$result"
    (Get-FileHash -Algorithm SHA256 -LiteralPath $result).Hash
} finally { Pop-Location }
