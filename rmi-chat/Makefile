# -------------------------------------------------------
# RMI Chat System — Makefile
# -------------------------------------------------------
JAVAC = javac
JAVA  = java
SRC   = ChatInterface.java ClientCallback.java ChatServer.java ChatClient.java

.PHONY: all compile server client clean

all: compile

compile:
	$(JAVAC) $(SRC)
	@echo "Compilation successful."

server:
	$(JAVA) ChatServer

# Pass HOST=<ip> to connect to a remote server, e.g.:  make client HOST=192.168.1.10
client:
	$(JAVA) ChatClient $(HOST)

clean:
	rm -f *.class
	@echo "Cleaned up .class files."
