def call(String scanTarget = '.', String severity = 'HIGH,CRITICAL', String exitCode = '0') {
    sh """
        trivy fs ${scanTarget} \
            --severity ${severity} \
            --exit-code ${exitCode} \
            --format table \
            -o trivy-fs-report.txt
        cat trivy-fs-report.txt
    """
    archiveArtifacts artifacts: 'trivy-fs-report.txt', allowEmptyArchive: true
}
