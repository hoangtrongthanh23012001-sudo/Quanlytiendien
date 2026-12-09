param(
    [string]$Database = 'railway',
    [string]$OutputDirectory = 'railway-import'
)

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$output = Join-Path $root $OutputDirectory
$quotedDatabase = '`' + $Database + '`'

New-Item -ItemType Directory -Force -Path $output | Out-Null

$schema = Get-Content -Raw -Encoding UTF8 (Join-Path $root 'sql/schema.sql')
$schema = $schema.Replace('`qltiendien`', $quotedDatabase)
$schema = $schema.Replace('DEFINER=`root`@`localhost` ', '')
$schema | Set-Content -Encoding UTF8 (Join-Path $output '01-schema.sql')

$accounts = Get-Content -Raw -Encoding UTF8 (Join-Path $root 'sql/taikhoan.sql')
$accounts = $accounts.Replace("'nguoidung'", "'khachhang'")
if ($accounts -match "face_descriptor") {
    $accounts = $accounts -replace '(?s).*?(?=INSERT INTO `taikhoan`)', ''
    $accounts = $accounts -replace '(?s)\R--\s*Indexes for dumped tables.*', ''
}
('USE ' + $quotedDatabase + ";`r`n" + $accounts) | Set-Content -Encoding UTF8 (Join-Path $output '02-taikhoan.sql')

$readings = Get-Content -Raw -Encoding UTF8 (Join-Path $root 'chisodien_202501_202606.sql')
('USE ' + $quotedDatabase + ";`r`n" + $readings) | Set-Content -Encoding UTF8 (Join-Path $output '03-chisodien.sql')

@"
USE $quotedDatabase;

UPDATE taikhoan
SET quyen = 'khachhang'
WHERE quyen = 'nguoidung';
"@ | Set-Content -Encoding UTF8 (Join-Path $output '04-normalize.sql')

Write-Host "Created Railway import files in: $output"