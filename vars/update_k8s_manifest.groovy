def call(Map config = [:]) {
    def manifestFile  = config.manifestFile ?: 'helm/multivendor/values.yaml'
    def imageRepo     = config.imageRepo
    def imageTag      = config.imageTag
    def repoUrl       = config.repoUrl ?: 'https://github.com/krishankumargupta111/multivendor.git'
    def branch        = config.branch ?: 'master'
    def credentialsId = config.credentialsId ?: 'github-token'

    if (!imageRepo || !imageTag) {
        error "update_k8s_manifest: 'imageRepo' and 'imageTag' are required."
    }

    withCredentials([usernamePassword(credentialsId: credentialsId, usernameVariable: 'GIT_USER', passwordVariable: 'GIT_PASS')]) {
        sh """
        set -e
        git config user.name "jenkins-cd-bot"
        git config user.email "jenkins-cd-bot@users.noreply.github.com"

        git fetch origin ${branch}
        git checkout -B ${branch} origin/${branch}

        sed -i '/repository: ${imageRepo}/!b;n;s/tag:.*/tag: ${imageTag}/' "${manifestFile}"

        git add "${manifestFile}"
        if git diff --staged --quiet; then
            echo "No changes in ${manifestFile} for tag ${imageTag}"
        else
            echo "Updated ${imageRepo} tag to ${imageTag} in ${manifestFile}"
            git commit -m "Update ${imageRepo} tag to ${imageTag} [skip ci]"
            git push "https://${GIT_USER}:${GIT_PASS}@github.com/krishankumargupta111/multivendor.git" "${branch}"
        fi
        """
    }
}
