#!/bin/bash

# ProductiveFlow Development Setup Script
# This script helps set up the development environment

echo "🚀 ProductiveFlow Development Setup"
echo "=================================="

# Check if required tools are installed
echo "Checking system requirements..."

# Check Node.js
if command -v node &> /dev/null; then
    echo "✅ Node.js: $(node --version)"
else
    echo "❌ Node.js not found. Please install Node.js from https://nodejs.org"
    exit 1
fi

# Check npm
if command -v npm &> /dev/null; then
    echo "✅ npm: $(npm --version)"
else
    echo "❌ npm not found. Please install Node.js which includes npm"
    exit 1
fi

# Check Java
if command -v java &> /dev/null; then
    echo "✅ Java: $(java --version | head -n 1)"
else
    echo "❌ Java not found. Please install Java 17+ from https://www.oracle.com/java/technologies/downloads/"
    echo "   Or install OpenJDK: brew install openjdk@17"
    exit 1
fi

# Check Maven
if command -v mvn &> /dev/null; then
    echo "✅ Maven: $(mvn --version | head -n 1)"
else
    echo "⚠️  Maven not found. Installing Maven..."
    if command -v brew &> /dev/null; then
        echo "Installing Maven using Homebrew..."
        brew install maven
        if [ $? -eq 0 ]; then
            echo "✅ Maven installed successfully"
        else
            echo "❌ Failed to install Maven via Homebrew"
            echo "   Please install manually from https://maven.apache.org/download.cgi"
            exit 1
        fi
    else
        echo "❌ Homebrew not found. Please install Maven manually:"
        echo "   1. Download from https://maven.apache.org/download.cgi"
        echo "   2. Extract and add to PATH"
        echo "   3. Or install Homebrew and run: brew install maven"
        exit 1
    fi
fi

# Check Git
if command -v git &> /dev/null; then
    echo "✅ Git: $(git --version)"
else
    echo "❌ Git not found. Please install Git from https://git-scm.com"
    exit 1
fi

echo ""
echo "🔧 Setting up project..."

# Setup frontend
echo "📦 Installing frontend dependencies..."
cd frontend
if [ -f "package.json" ]; then
    npm install
    if [ $? -eq 0 ]; then
        echo "✅ Frontend dependencies installed"
    else
        echo "❌ Failed to install frontend dependencies"
        exit 1
    fi
else
    echo "❌ frontend/package.json not found"
    exit 1
fi

# Setup backend
echo "📦 Installing backend dependencies..."
cd ../backend
if [ -f "pom.xml" ]; then
    mvn clean compile
    if [ $? -eq 0 ]; then
        echo "✅ Backend compiled successfully"
    else
        echo "❌ Failed to compile backend"
        exit 1
    fi
else
    echo "❌ backend/pom.xml not found"
    exit 1
fi

cd ..

echo ""
echo "🎉 Setup completed successfully!"
echo ""
echo "📋 Next steps:"
echo "1. Set up MongoDB Atlas (see docs/SETUP_GUIDE.md)"
echo "2. Configure environment variables"
echo "3. Start development servers:"
echo ""
echo "   Backend:  cd backend && mvn spring-boot:run"
echo "   Frontend: cd frontend && npm start"
echo ""
echo "📚 Documentation:"
echo "   - Main README: README.md"
echo "   - Setup Guide: docs/SETUP_GUIDE.md"
echo "   - API Docs: docs/API_DOCUMENTATION.md"
echo ""
echo "Happy coding! 🚀"
