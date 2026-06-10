<a id="readme-top"></a>

[![Java CI with Gradle][ci-badge]][ci-url]
[![Contributors][contributors-shield]][contributors-url]
[![Forks][forks-shield]][forks-url]
[![Stargazers][stars-shield]][stars-url]
[![Issues][issues-shield]][issues-url]

<!-- TABLE OF CONTENTS -->
<details>
  <summary>Table of Contents</summary>
  <ol>
    <li>
      <a href="#about-the-project">About The Project</a>
      <ul>
        <li><a href="#built-with">Built With</a></li>
      </ul>
    </li>
    <li>
      <a href="#getting-started">Getting Started</a>
      <ul>
        <li><a href="#prerequisites">Prerequisites</a></li>
        <li><a href="#installation">Installation</a></li>
      </ul>
    </li>
    <li><a href="#usage">Usage</a></li>
    <li><a href="#contributing">Contributing</a></li>
    <li><a href="#license">License</a></li>
    <li><a href="#contact">Contact</a></li>
    <li><a href="#acknowledgments">Acknowledgments</a></li>
  </ol>
</details>



<!-- ABOUT THE PROJECT -->
## About The Project

A high-performance, standalone command-line file compression utility written in Kotlin. The project leverages the **Canonical Huffman Coding** algorithm to achieve lossless binary data compression. 

### Built With

* [![Kotlin][Kotlin.org]][Kotlin-url]
* [![Gradle][Gradle.org]][Gradle-url]
* [![JUnit5][JUnit.org]][JUnit-url]

<p align="right">(<a href="#readme-top">back to top</a>)</p>

<!-- ARCHITECTURE -->
## Technical Architecture & Core Components

The system is engineered using a highly decoupled architecture split into two discrete functional boundaries:

```text
       [ App.kt ]  <--->  OS File System (File I/O)
           |
     (InputStream / OutputStream Chaining)
           v
   [ HuffmanLib.kt ] 
     ├── BitWriter & BitReader (Bit-level Packing)
     ├── PriorityQueue Encoder (Immutable Trees)
     └── Pointer-Walking Decoder (Mutable Nodes)
```

### 1. Application Runner Driver (`App.kt`)
Acts as the external CLI wrapper interface. It isolates the engine from underlying storage constraints by validating file paths, evaluating action mode flags, and translating exceptions into user-friendly diagnostic logs. It initializes high-performance, buffered pipelines on stream primitives.

### 2. Core Transformation Library (`HuffmanLib.kt`)
An encapsulated module containing the compression engine and internal structures. All helper nodes, encoders, and code managers are marked `private` to safeguard module states.
*   **Compression Lifecycle**: Streams data bytes \(\rightarrow\) evaluates exact frequencies \(\rightarrow\) generates an optimal immutable tree via a `PriorityQueue` \(\rightarrow\) derives standardized code lengths \(\rightarrow\) streams a optimized bit-header followed by byte-packed tokens using a custom `BitWriter`.
*   **Decompression Lifecycle**: Restores the 32-bit source size token \(\rightarrow\) rebuilds the symbol-to-length metadata map \(\rightarrow\) reconstructs a fast, mutable traversal pointer-tree \(\rightarrow\) routes sequential bits via `BitReader` until hitting character leaves.

<p align="right">(<a href="#readme-top">back to top</a>)</p>


<!-- GETTING STARTED -->
## Getting Started

To set up a local copy of this archiver up and running, follow these simple installation and build steps.

### Prerequisites

This application runs on the Java Virtual Machine. You only need a Java Development Kit (JDK) installed on your machine.
* **JDK 17 or higher** (Recommended: Eclipse Temurin OpenJDK)
  You can check your current Java version in your terminal using:
  ```sh
  java -version
  ```

### Installation

1. Clone the repository
   ```sh
   git clone https://github.com/cybulskii-vladimir/huffman-archiver.git
   ```
2. Navigate into the root directory
   ```sh
   cd huffman-archiver
   ```
3. Build the project and download all dependencies via the Gradle Wrapper
   ```sh
   ./gradlew build
   ```
4. Verify everything works by executing the integration test suite
   ```sh
   ./gradlew test
   ```
5. Change git remote URL if you fork the project to avoid accidental pushes to the base repository
   ```sh
   git remote set-url origin github_username/huffman-archiver
   git remote -v # confirm the changes
   ```

<p align="right">(<a href="#readme-top">back to top</a>)</p>




<!-- USAGE EXAMPLES -->
## Usage

This project operates as a CLI application. Since it compiles natively to the JVM, you can interact with it using the built-in Gradle task manager to pipe files through the archiver.

### 1. File Archiving & Compression (`-a` / `--archive`)
To compress your raw source files into an optimized binary format, use the `-a` or `--archive` flag. Pass your source file path followed by the destination path:
```sh
./gradlew run --args="-a text.txt document.huff"
```

### 2. File Extracting & Decompression (`-u` / `--unarchive`)
To extract an archive back into its exact original format, use the `-u` or `--unarchive` flag:
```sh
./gradlew run --args="-u document.huff recovered.txt"
```

### 3. Integrity Validation
You can confirm that the decompression cycle was perfectly lossless by running a file diff. If the data blocks match identically, the command returns zero terminal output:
```sh
diff text.txt recovered.txt
```

### 4. Accessing the Syntax Guidelines (`-h` / `--help`)
If you forget the syntax parameters, trigger the help driver menu:
```sh
./gradlew run --args="-h"
```

<p align="right">(<a href="#readme-top">back to top</a>)</p>



<!-- CONTRIBUTING -->
## Contributing

Contributions are what make the open source community such an amazing place to learn, inspire, and create. Any contributions you make are **greatly appreciated**.

If you have a suggestion that would make this better, please fork the repo and create a pull request. You can also simply open an issue with the tag "enhancement".
Don't forget to give the project a star! Thanks again!

1. Fork the Project
2. Create your Feature Branch (`git checkout -b feature/AmazingFeature`)
3. Commit your Changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the Branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

<p align="right">(<a href="#readme-top">back to top</a>)</p>

### Top contributors:

<a href="https://github.com/cybulskii-vladimir/huffman-archiver/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=cybulskii-vladimir/huffman-archiver" alt="contrib.rocks image" />
</a>



<!-- LICENSE -->
## License

Distributed under the MIT License. See `LICENSE.txt` for more information.

<p align="right">(<a href="#readme-top">back to top</a>)</p>



<!-- CONTACT -->
## Contact

Mail - v.a.tsibulsky@gmail.com

Project Link: [https://github.com/cybulskii-vladimir/huffman-archiver](https://github.com/cybulskii-vladimir/huffman-archiver)

<p align="right">(<a href="#readme-top">back to top</a>)</p>


<!-- MARKDOWN LINKS & IMAGES -->
<!-- https://www.markdownguide.org/basic-syntax/#reference-style-links -->
[ci-badge]: https://github.com/cybulskii-vladimir/huffman-archiver/actions/workflows/gradle.yml/badge.svg
[ci-url]: https://github.com/cybulskii-vladimir/huffman-archiver/actions/workflows/gradle.yml
[contributors-shield]: https://img.shields.io/github/contributors/cybulskii-vladimir/huffman-archiver.svg?style=for-the-badge
[contributors-url]: https://github.com/cybulskii-vladimir/huffman-archiver/graphs/contributors
[forks-shield]: https://img.shields.io/github/forks/cybulskii-vladimir/huffman-archiver.svg?style=for-the-badge
[forks-url]: https://github.com/cybulskii-vladimir/huffman-archiver/network/members
[stars-shield]: https://img.shields.io/github/stars/cybulskii-vladimir/huffman-archiver.svg?style=for-the-badge
[stars-url]: https://github.com/cybulskii-vladimir/huffman-archiver/stargazers
[issues-shield]: https://img.shields.io/github/issues/cybulskii-vladimir/huffman-archiver.svg?style=for-the-badge
[issues-url]: https://github.com/cybulskii-vladimir/huffman-archiver/issues
[license-shield]: https://img.shields.io/github/license/cybulskii-vladimir/huffman-archiver.svg?style=for-the-badge
[license-url]: https://github.com/cybulskii-vladimir/huffman-archiver/blob/master/LICENSE.txt
[Kotlin-url]: https://kotlinlang.org
[Gradle-url]: https://gradle.org
[JUnit-url]: https://junit.org

<!-- Shields.io badges. You can a comprehensive list with many more badges at: https://github.com/inttter/md-badges -->
[Kotlin.org]: https://img.shields.io/badge/Kotlin-%237F52FF.svg?logo=kotlin&logoColor=white
[Gradle.org]: https://img.shields.io/badge/Gradle-02303A?style=for-the-badge&logo=Gradle&logoColor=white
[JUnit.org]: https://img.shields.io/badge/JUnit5-C21325?logo=junit5&logoColor=fff
[Next.js]: https://img.shields.io/badge/next.js-000000?style=for-the-badge&logo=nextdotjs&logoColor=white
[Next-url]: https://nextjs.org/
[React.js]: https://img.shields.io/badge/React-20232A?style=for-the-badge&logo=react&logoColor=61DAFB
[React-url]: https://reactjs.org/
[Vue.js]: https://img.shields.io/badge/Vue.js-35495E?style=for-the-badge&logo=vuedotjs&logoColor=4FC08D
[Vue-url]: https://vuejs.org/
[Angular.io]: https://img.shields.io/badge/Angular-DD0031?style=for-the-badge&logo=angular&logoColor=white
[Angular-url]: https://angular.io/
[Svelte.dev]: https://img.shields.io/badge/Svelte-4A4A55?style=for-the-badge&logo=svelte&logoColor=FF3E00
[Svelte-url]: https://svelte.dev/
[Laravel.com]: https://img.shields.io/badge/Laravel-FF2D20?style=for-the-badge&logo=laravel&logoColor=white
[Laravel-url]: https://laravel.com
[Bootstrap.com]: https://img.shields.io/badge/Bootstrap-563D7C?style=for-the-badge&logo=bootstrap&logoColor=white
[Bootstrap-url]: https://getbootstrap.com
[JQuery.com]: https://img.shields.io/badge/jQuery-0769AD?style=for-the-badge&logo=jquery&logoColor=white
[JQuery-url]: https://jquery.com 
