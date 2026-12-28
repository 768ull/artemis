on run
    set bundlePath to POSIX path of (path to me)
    set launchScript to bundlePath & "Contents/Resources/launch-in-terminal.sh"
    tell application "Terminal"
        activate
        do script "bash " & quoted form of launchScript
    end tell
end run
