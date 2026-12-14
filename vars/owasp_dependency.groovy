def call(String installationName = 'DP-Check') {
    dependencyCheck(
        dependencyCheckInstallation: installationName,
        additionalArguments: '--scan . --format HTML --format JSON --out ./dependency-check-report'
    )
    dependencyCheckPublisher pattern: 'dependency-check-report/dependency-check-report.*'
}
