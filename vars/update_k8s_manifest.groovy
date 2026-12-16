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
        sh '''
        set -euo pipefail

        git config user.name "jenkins-cd-bot"
        git config user.email "jenkins-cd-bot@users.noreply.github.com"

        git fetch origin "$BRANCH"
        git checkout -B "$BRANCH" "origin/$BRANCH"

        sed -i "/^[[:space:]]*repository:[[:space:]]*${IMAGE_REPO//\//\\/}[[:space:]]*\$/!b;n;s/\\(^[[:space:]]*tag:[[:space:]]*\\).*/\\1${IMAGE_TAG}/" "$MANIFEST_FILE"

        git add "$MANIFEST_FILE"
        if git diff --staged --quiet; then
            echo "No changes in $MANIFEST_FILE for tag $IMAGE_TAG"
        else
            echo "Updated $IMAGE_REPO tag to $IMAGE_TAG in $MANIFEST_FILE"
            git commit -m "Update ${IMAGE_REPO} tag to ${IMAGE_TAG} [skip ci]"
            AUTH_URL=$(echo "$REPO_URL" | sed -E "s#https://#https://${GIT_USER}:${GIT_PASS}@#")
            git push "$AUTH_URL" "$BRANCH"
        fi
        '''
    }
}
