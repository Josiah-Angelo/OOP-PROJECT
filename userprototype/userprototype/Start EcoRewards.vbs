Set fso = CreateObject("Scripting.FileSystemObject")
currentDir = fso.GetAbsolutePathName(fso.GetParentFolderName(WScript.ScriptFullName))
Set WshShell = CreateObject("WScript.Shell")
WshShell.CurrentDirectory = currentDir
WshShell.Run "Run-EcoRewards.bat", 0, False
