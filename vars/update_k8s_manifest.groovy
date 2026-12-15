def call(Map config = [:]) {
    def manifestFile  = config.get('manifestFile')
    def imageRepoArg  = config.get('imageRepo')
    def imageTag      = config.get('imageTag')
    def repoUrl       = config.get('repoUrl', 'https://github.com/krishankumargupta111/multivendor.git')
    def branch        = config.get('branch', 'master')
    def credentialsId = config.get('credentialsId', 'github-token')
    def gitUserName   = config.get('gitUserName', 'jenkins-cd-bot')
    def gitUserEmail  = config.get('gitUserEmail', 'jenkins-cd@example.com')

    if (!manifestFile || !imageRepoArg || !imageTag) {
        error "update_k8s_manifest ke liye manifestFile, imageRepo, aur imageTag zaroori hain."
    }

    def imageRepos = (imageRepoArg instanceof List) ? imageRepoArg : [imageRepoArg]

    // Repo URL se https:// hata kar clean path banayein taaki credentials safely inject hon
    def cleanRepoPath = repoUrl.replaceFirst(/^https?:\/\//, '')

    def sedCommands = imageRepos.collect { repo ->
        """sed -i "s|${repo}:[^[:space:]\\"']*|${repo}:${imageTag}|g" "${manifestFile}" """
    }.join('\n')

    withCredentials([usernamePassword(
        credentialsId: credentialsId,
        usernameVariable: 'GIT_USER',
        passwordVariable: 'GIT_TOKEN'
    )]) {
        sh """
            set -e
            git config user.name "${gitUserName}"
            git config user.email "${gitUserEmail}"

            # Remote branch ke saath sync karein taaki non-fast-forward push error na aaye
            git fetch origin "${branch}"
            git checkout -B "${branch}" "origin/${branch}"

            ${sedCommands}

            git add "${manifestFile}"
            if git diff --staged --quiet; then
                echo "No changes in ${manifestFile} for tag ${imageTag}"
            else
                git commit -m "CD: update frontend & backend images to ${imageTag} [skip ci]"
                git push "https://\${GIT_USER}:\${GIT_TOKEN}@${cleanRepoPath}" "HEAD:${branch}"
            fi
        """
    }
}
