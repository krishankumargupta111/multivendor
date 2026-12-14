def call() {
    sh """
        trivy fs . --severity HIGH,CRITICAL --exit-code 0 --format table -o trivy-fs-report.txt
        cat trivy-fs-report.txt
    """
    archiveArtifacts artifacts: 'trivy-fs-report.txt', allowEmptyArchive: true
}
