[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
Add-Type -AssemblyName System.Runtime.WindowsRuntime
[Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager,Windows.Media.Control,ContentType=WindowsRuntime] | Out-Null
$asTask = ([System.WindowsRuntimeSystemExtensions].GetMethods() | Where-Object { $_.Name -eq 'AsTask' -and $_.GetParameters().Count -eq 1 -and $_.GetParameters()[0].ParameterType.Name -eq 'IAsyncOperation`1' })[0]
while ($true) {
    $line = [Console]::In.ReadLine()
    if ($line -eq $null -or $line -eq 'quit') { break }
    try {
        $op = [Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager]::RequestAsync()
        $task = $asTask.MakeGenericMethod([Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager]).Invoke($null, @($op))
        $task.Wait(1000) | Out-Null
        $mgr = $task.Result
        $sess = $mgr.GetCurrentSession()
        if ($sess -eq $null) {
            'NONE'
        } else {
            $p = $sess.TryGetMediaPropertiesAsync()
            $ptask = $asTask.MakeGenericMethod([Windows.Media.Control.GlobalSystemMediaTransportControlsSessionMediaProperties]).Invoke($null, @($p))
            $ptask.Wait(1000) | Out-Null
            $props = $ptask.Result
            $tl = $sess.GetTimelineProperties()
            'TITLE:' + $props.Title
            'ARTIST:' + $props.Artist
            'POS:' + [int][math]::Floor($tl.Position.TotalSeconds)
            'DUR:' + [int][math]::Floor($tl.EndTime.TotalSeconds)
            'STATUS:' + $sess.GetPlaybackInfo().PlaybackStatus
        }
    } catch {
        'ERROR'
    }
    'END'
}
