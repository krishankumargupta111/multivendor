def call(String imageName, String tag = 'v1', String contextPath = '.', String dockerfilePath = 'Dockerfile') {
    sh """
        docker build \
            -f ${dockerfilePath} \
            -t ${imageName}:${tag} \
            ${contextPath}
    """
}
