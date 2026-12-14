def call(String sonarToolName = 'Mysonar', String projectKey = 'multivendor', String projectName = 'multivendor') {
    def scannerHome = tool sonarToolName
    withSonarQubeEnv('SonarQube') {
        sh """
            ${scannerHome}/bin/sonar-scanner \
                -Dsonar.projectKey=${projectKey} \
                -Dsonar.projectName=${projectName} \
                -Dsonar.sources=.
        """
    }
}
