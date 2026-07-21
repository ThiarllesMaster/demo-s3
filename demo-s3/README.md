This project it has been developed to test our knowledge about the Spring and the S3. 
Steps to execute the project 
1. Create the bucket: spring-boot-files-dev-12345
2. Launch the instance EC2 having one script to install the JDK17 and the git 
3. Associate the Role to the Instance EC2


Script inside the EC2 server 
cd /home/ubuntu 
#clone the project 
git clone https://....
cd /repository_project 
chmod +x mvnw
./mvnw clean package -DskipTests
#Execute the jar 
java -jar target/myjar.jar 
