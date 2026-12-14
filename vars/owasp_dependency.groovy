def call() {
    dependencyCheck(
        odInstallation: 'DP-Check',
        additionalArguments: '--scan . --format HTML --format JSON --out ./dependency-check-report'
    )
    dependencyCheckPublisher pattern: 'dependency-check-report/dependency-check-report.*'
}
