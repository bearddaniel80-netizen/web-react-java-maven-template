# toolbox/net-beans/tool.ps1
@{
    Kind        = 'image'
    Flag        = 'beans'
    Category    = 'IDE'
    Description = 'apache java IDE.'

    Image       = 'toolbox_netbeans'
    Ports       = @('6080:6080')
    Volumes     = @(
        'netbeans-projects:/home/developer/NetBeansProjects'
        'netbeans-config:/home/developer/.netbeans'
    )
}