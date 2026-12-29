package setting.server;

import java.io.*; // 입출력 관련 클래스
import java.net.*; // 네트워크 관련 클래스
import java.util.Scanner; // 사용자 입력을 처리하기 위한 Scanner 클래스
// 서버 프로그램: 클라이언트와 문자열을 주고받는 기능 제공
public class Server {
 public static void main(String[] args) {
 ServerSocket serverSocket = null; // 서버 소켓 객체
 Socket clientSocket = null; // 클라이언트와의 연결 소켓
BufferedReader in = null; // 클라이언트에서 받은 데이터를 읽는 입력 스트림
PrintWriter out = null; // 클라이언트로 데이터를 보내는 출력 스트림
 Scanner sc = new Scanner(System.in); // 서버 사용자 입력 처리
 try {
// 서버 소켓 생성(포트 번호 5000 사용)
 serverSocket = new ServerSocket(5000);
System.out.println("연결을 기다리고 있음");
// 클라이언트의 연결 요청을 수락
 clientSocket = serverSocket.accept();
System.out.println("클라이언트와 연결되었음");
//클라이언트와 데이터를 주고받기 위한 스트림 생성
out = new PrintWriter(clientSocket.getOutputStream()); // 클라이언트로 데이터 출력
in = new BufferedReader(new
InputStreamReader(clientSocket.getInputStream())); // 클라이언트에서 데이터 입력
//클라이언트와의 통신 처리
while (true) {
String msg = in.readLine(); // 클라이언트가 보낸 메시지를 읽음
//클라이언트가 "quit" 명령을 보낼 경우 연결 종료
if (msg.equalsIgnoreCase("quit")) {
System.out.println("클라이언트에서 연결을 종료하였음");
break; // 반복문 종료
}
//클라이언트로부터 받은 메시지 출력
System.out.println("클라이언트가 보낸 문자열: " + msg);
//서버 사용자 입력 처리
System.out.print("클라이언트로 보낼 문자열을 입력하고 엔터키를 누르세요: ");
String omsg = sc.nextLine(); // 사용자 입력받기
//클라이언트로 메시지 전송
out.write(omsg + "\n"); // 메시지 출력 스트림에 쓰기
out.flush(); // 출력 스트림 강제 플러시(전송)
}
//리소스 정리: 출력 스트림, 소켓 닫기
out.close();
clientSocket.close();
serverSocket.close();
} catch (IOException e) {
//입출력 예외 처리
e.printStackTrace();
}
}
}