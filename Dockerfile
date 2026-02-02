# Development environment for Minecraft Spigot plugin
FROM eclipse-temurin:22-jdk

# Install system dependencies
RUN apt-get update && apt-get install -y \
    maven \
    git \
    curl \
    wget \
    nano \
    && rm -rf /var/lib/apt/lists/*

# Set working directory
WORKDIR /workspace

# Copy project files
COPY . .

# Default to bash shell
CMD ["/bin/bash"]