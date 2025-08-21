# TCP CLIENT

import socket
import time
import random

HOST = "192.168.1.107"  # replace with your Android TV IP
PORT = 5000

def main():
    while True:
        try:
            # Establish connection
            print("Connecting to server...")
            with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as s:
                s.connect((HOST, PORT))
                print("Connected!")

                # Keep sending coordinates
                while True:
                    x = 200 # random.randint(0, 1000)
                    y = 200 #random.randint(0, 600)

                    message = f"{x},{y}\n"
                    print(f"Sent: {x},{y}")
                    s.sendall(message.encode())
                    time.sleep(1)  # send every second

                    message = f"left\n"
                    print(f"Sent: left")
                    time.sleep(1)  # send every second

        except ConnectionRefusedError:
            print("Server not available, retrying in 5 seconds...")
            time.sleep(5)
        except BrokenPipeError:
            print("Connection lost, reconnecting in 5 seconds...")
            time.sleep(5)
        except Exception as e:
            print("Unexpected error:", e)
            time.sleep(5)

if __name__ == "__main__":
    main()




# # # TCP SERVER
# import socket
# import time
# import random

# HOST = "0.0.0.0"  # listen on all interfaces
# PORT = 12000

# def main():
#     with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as s:
#         s.bind((HOST, PORT))
#         s.listen()
#         print(f"Server listening on {HOST}:{PORT}")

#         conn, addr = s.accept()
#         with conn:
#             print(f"Client connected: {addr}")
#             while True:
#                 # Generate random coordinates as an example
#                 x = random.randint(0, 1000)
#                 y = random.randint(0, 600)
#                 message = f"{x},{y}\n"
#                 try:
#                     conn.sendall(message.encode())
#                     print(f"Sent: {x},{y}")
#                 except BrokenPipeError:
#                     print("Client disconnected, waiting for reconnection...")
#                     break
#                 time.sleep(1)  # send every 1 second

# if __name__ == "__main__":
#     while True:
#         main()
