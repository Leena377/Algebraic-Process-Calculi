# Use a Java 6 JDK as the base image
FROM openjdk:6-jdk

# 1. Install Scala 2.8.1 under /opt/scala
WORKDIR /opt
COPY scala-2.8.1.final.tgz /opt/
RUN tar --no-same-owner -xzf scala-2.8.1.final.tgz \
 && mv scala-2.8.1.final scala \
 && rm -rf scala/{doc,man,src,notes} \
 && rm -f scala/lib/scala-swing.jar \
 && rm scala-2.8.1.final.tgz

# 2. Put scala/bin on the PATH
ENV PATH=/opt/scala/bin:$PATH

# 3. Copy your project files into /app
WORKDIR /app
COPY . /app

# 4. Verify at build time that the files are present
RUN ls -la /app

# 5. Default command: compile and run Hello.scalaemaphore
CMD ["sh","-c","echo '🔨 Compiling…' && scalac twoPlaceBufferSimplifiedImpl.scala && echo '✅ Compilation finished — now running…' &&scala twoPlaceBufferSimplifiedImpl"]
