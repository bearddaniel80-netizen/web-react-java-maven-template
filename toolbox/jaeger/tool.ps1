# toolbox/jaeger/tool.ps1
@{
    Kind        = 'compose'
    Category    = 'Test'
    Description = 'start trace api analysis; MEDIUM.'

    Archives    = @(
        'grafana.tar.gz'
        'prometheus.tar.gz'
    )
}