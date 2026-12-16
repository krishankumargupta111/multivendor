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
        withEnv([
            "MANIFEST_FILE=${manifestFile}",
            "IMAGE_REPO=${imageRepo}",
            "IMAGE_TAG=${imageTag}",
            "REPO_URL=${repoUrl}",
            "BRANCH=${branch}"
        ]) {
            sh '''
            set -e
            git config user.name "jenkins-cd-bot"
            git config user.email "jenkins-cd@example.com"

            git fetch origin "$BRANCH"
            git checkout -B "$BRANCH" "origin/$BRANCH"

            sed -i "\\#repository: ${IMAGE_REPO}# !b;n;s|tag:.*|tag: ${IMAGE_TAG}|" "$MANIFEST_FILE"

            git add "$MANIFEST_FILE"
            if git diff --staged --quiet; then
                echo "No changes in $MANIFEST_FILE for tag $IMAGE_TAG"
            else
                echo "Updated $IMAGE_REPO tag to $IMAGE_TAG in $MANIFEST_FILE"
                git commit -m "Update ${IMAGE_REPO} tag to ${IMAGE_TAG} [skip ci]"
                git push "https://${GIT_USER}:${GIT_PASS}@github.com/krishankumargupta111/multivendor.git" "$BRANCH"
            fi
            '''
        }
    }
}
