- name: Setup Gradle
  uses: gradle/actions/setup-gradle@v4

- name: Build with Gradle
  run: gradle assembleDebug
