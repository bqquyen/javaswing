#!/bin/bash

echo "Deleting old .class files..."
find . -name "*.class" -type f -delete

echo "Cleaning old build..."
rm -rf out
mkdir -p out

echo "Finding Java files..."

JAVA_FILES=$(find ui database dao model service -name "*.java")

if [ -z "$JAVA_FILES" ]; then
    echo "No .java files found!"
    exit 1
fi

echo "Compiling Java files..."

javac -encoding UTF-8 -d out -cp ".:lib/mssql-jdbc-13.4.0.jre11.jar:lib/poi-5.2.5.jar:lib/poi-ooxml-5.2.5.jar:lib/commons-collections4-4.4.jar:lib/commons-compress-1.26.1.jar:lib/commons-codec-1.16.1.jar:lib/SparseBitSet-1.3.jar:lib/log4j-api-2.23.1.jar" $JAVA_FILES

if [ $? -ne 0 ]; then
    echo "Compile failed!"
    exit 1
fi

echo "Compile success!"
echo "Running app..."

java -cp "out:lib/mssql-jdbc-13.4.0.jre11.jar:lib/poi-5.2.5.jar:lib/poi-ooxml-5.2.5.jar:lib/commons-collections4-4.4.jar:lib/commons-compress-1.26.1.jar:lib/commons-codec-1.16.1.jar:lib/SparseBitSet-1.3.jar:lib/log4j-api-2.23.1.jar" ui.loginui
