def call(String installationName = 'DP-Check') {
    dependencyCheck(
        odcInstallation: installationName,
        additionalArguments: '--scan . --format HTML --format JSON --out ./dependency-check-report'
    )
    dependencyCheckPublisher pattern: 'dependency-check-report/dependency-check-report.*'
}
