# Java REST API Examples: Micronaut, Quarkus, Spring Boot, and Helidon

This repository contains example OAuth 2.0 resource servers built with imperative and reactive versions of Micronaut, Quarkus, Spring Boot, and Helidon. See the [imperative](imperative/demo.adoc) and [reactive](reactive/demo.adoc) demo scripts to see how these examples were created.

**Prerequisites:** [Java 25 with GraalVM](https://sdkman.io/) and [HTTPie](https://httpie.io/).

* [Getting Started](#getting-started)
* [Links](#links)
* [Help](#help)
* [License](#license) 

**Events:**

- [Virtual JUG: May 23, 2024](https://speakerdeck.com/mraible/reactive-java-rest-apis-ftw-virtual-jug-2024)

> [!TIP]
> See [releases](https://github.com/mraible/java-rest-api-examples/releases) for the code from a specific event.

## Getting Started

Click the button below to open this project in GitHub Codespaces. It includes GraalVM for JDK 25, JDK 27, Maven, and Docker.

[![Open in GitHub Codespaces](https://github.com/codespaces/badge.svg)](https://codespaces.new/mraible/java-rest-api-examples)

Or, if you'd rather try things locally, clone this repository:

```bash
git clone https://github.com/mraible/java-rest-api-examples.git
```

You will need a JDK with GraalVM and its native-image compiler. Using [SDKMAN](https://sdkman.io), run the following command and set it as the default:

```bash
sdk install java 25.5.5.0+3-graalce
```

The reactive Helidon example requires Java 27, so install it too:

```bash
sdk install java 27.0.0.0+35-tem
```

Next, you'll need a [free Auth0 developer account](https://auth0.com/signup). 

Install the [Auth0 CLI](https://github.com/auth0/auth0-cli#installation) and run `auth0 login` to connect it to your account.

Create an access token using Auth0's CLI:

```shell
auth0 test token -a https://<your-auth0-domain>/api/v2/ -s openid
```

Set the access token as a `TOKEN` environment variable in a terminal window.

```shell
TOKEN=eyJraWQiOiJYa2pXdjMzTDRBYU1ZSzNGM...
```

Change the following files for each framework to match your Auth0 domain:

- Micronaut: `micronaut/src/main/resources/application.properties`
- Quarkus: `quarkus/src/main/resources/application.properties`
- Spring Boot: `spring-boot/src/main/resources/application.properties`
- Helidon: `helidon/src/main/resources/application.properties`

You can start each app using its CLI, Gradle, or Maven. Note that you will only be able to start one at a time since they all run on port 8080.

- Micronaut: `./gradlew run`
- Quarkus: `quarkus dev`
- Spring Boot: `./gradlew bootRun`
- Helidon: `helidon dev`

Then, you can test them with an access token and HTTPie.

Use HTTPie to pass the JWT in as a bearer token in the `Authorization` header.

```bash
http :8080/hello Authorization:"Bearer $TOKEN"
```

You should see your email address printed to your terminal.

You can also build and run each example as a native app.

- Micronaut: `./gradlew nativeCompile`
- Quarkus: `quarkus build --native`
- Spring Boot: `./gradlew nativeCompile`
- Helidon: `mvn package -Pnative-image` (imperative) or `mvn package -Pjlink-image` (reactive, which uses a jlink image because Helidon 27 requires Java 27 and GraalVM releases are based on Java 25)

Then, start each app as a native executable.

- Micronaut: `./build/native/nativeCompile/app`
- Quarkus: `./build/quarkus-1.0.0-SNAPSHOT-runner`
- Spring Boot:  `./build/native/nativeCompile/spring-boot`
- Helidon: `./target/helidon` (imperative) or `./target/helidon-jri/bin/start` (reactive)

## Links

This example uses the following open source libraries:

* [Micronaut](https://micronaut.io)
* [Quarkus](https://quarkus.io)
* [Spring Boot](https://spring.io/projects/spring-boot)
* [Helidon](https://helidon.io)

## Help

Please post any questions as issues in this repo or start a [discussion](https://github.com/mraible/java-rest-api-examples/discussions).

## License

Apache 2.0, see [LICENSE](LICENSE).
