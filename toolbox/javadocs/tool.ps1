# toolbox/javadocs/tool.ps1
@{
    Kind        = 'compose'
    Category    = 'Documentation'
    Description = 'aggregate through gradle.'

    Archives    = @('caddy.tar.gz')
    NoEnvFile   = $true
}