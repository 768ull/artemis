; ARTEMIS Windows 10 x64 installer
; Built by .github/workflows/windows-installer.yml
#define AppName "ARTEMIS"
#define AppVersion "1.0.0"
#define AppPublisher "ARTEMIS Project"
#define AppURL "https://github.com/768ull/artemis"

[Setup]
AppId={{7F0A632D-4E43-47B5-9D52-9A5E1C8B2D10}
AppName={#AppName}
AppVersion={#AppVersion}
AppPublisher={#AppPublisher}
AppPublisherURL={#AppURL}
AppSupportURL={#AppURL}
AppUpdatesURL={#AppURL}
AppComments=Android automation and testing console
LicenseFile=..\..\LICENSE
DefaultDirName={localappdata}\Programs\ARTEMIS
DefaultGroupName=ARTEMIS
DisableProgramGroupPage=yes
PrivilegesRequired=lowest
ArchitecturesAllowed=x64
ArchitecturesInstallIn64BitMode=x64
MinVersion=10.0
OutputDir=..\..\dist\installer
OutputBaseFilename=ARTEMIS-Setup-Windows-x64
UninstallDisplayIcon={sys}\shell32.dll,13
Compression=lzma2/ultra64
SolidCompression=yes
WizardStyle=modern
SetupLogging=yes
CloseApplications=no
Uninstallable=yes

[Languages]
Name: "brazilianportuguese"; MessagesFile: "compiler:Languages\\BrazilianPortuguese.isl"
Name: "english"; MessagesFile: "compiler:Default.isl"

[Tasks]
Name: "desktopicon"; Description: "Create a desktop shortcut"; GroupDescription: "Additional shortcuts:"; Flags: unchecked

[Files]
Source: "..\..\*"; DestDir: "{app}"; Flags: ignoreversion recursesubdirs createallsubdirs; Excludes: ".git\*;.github\*;.venv\*;node_modules\*;apps\showcase_ui\node_modules\*;apps\showcase_ui\.angular\*;tests\*;.pytest_cache\*;.ruff_cache\*;build\*;dist\*;*.pyc;*.pyo;*.log;*.tmp;*.egg-info\*;.artemis_paused\*;traces\*;scratch\*;outputs\*"

[Icons]
Name: "{autoprograms}\ARTEMIS"; Filename: "{app}\start.bat"; WorkingDir: "{app}"; Comment: "Start the ARTEMIS Android automation console"
Name: "{autodesktop}\ARTEMIS"; Filename: "{app}\start.bat"; WorkingDir: "{app}"; Tasks: desktopicon; Comment: "Start the ARTEMIS Android automation console"

[Run]
Filename: "{app}\start.bat"; Description: "Launch ARTEMIS"; WorkingDir: "{app}"; Flags: shellexec postinstall nowait skipifsilent

[UninstallDelete]
Type: filesandordirs; Name: "{app}\.venv"
Type: filesandordirs; Name: "{app}\apps\showcase_ui\node_modules"
