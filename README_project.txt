In order to send information to the server, one must fist run the class TCPServer inside the Server package.
After it has been run, the program can be stared normally, from the Main class. 

The message: "Recieved: Santa received gift ~1~ from Reindeer  #1" (for example) should be seen in the console.
In case the connection was not successful or there are other error, the message: "readline:Connection refused: connect" 
will appear in the console. The other threads will still run normally. 