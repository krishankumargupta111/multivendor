def call(Map config = [:]) {
    def manifestFile = config.manifestFile ?: 'helm/multivendor/values.yaml'
    def imageRepo    = config.imageRepo
    def imageTag     = config.imageTag
    def repoUrl      = config.repoUrl
    def branch       = config.branch ?: 'master'
    def credentialsId = config.credentialsId

    withCredentials([string(credentialsId: credentialsId, variable: 'GIT_TOKEN')]) {
        sh """
        set -e
        git config user.name "jenkins-cd-bot"
        git config user.email "jenkins-cd@example.com"
        git fetch origin ${branch}
        git checkout -B ${branch} origin/${branch}

        sed -i '/repository: ${imageRepo}/!b;n;s/tag:.*/tag: ${imageTag}/' "${manifestFile}"

        git add "${manifestFile}"
        if git diff --staged --quiet; then
            echo "No changes in ${manifestFile} for tag ${imageTag}"
        else
            echo "Updated ${imageRepo} tag to ${imageTag} in ${manifestFile}"
        fi
        """
    }
}
