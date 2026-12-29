package setting.server;

import java.io.*; // 입출력 관련 클래스
import java.net.Socket; // 소켓 관련 클래스
import java.util.Scanner; // 사용자 입력을 처리하기 위한 Scanner 클래스
// 클라이언트 프로그램: 서버와 문자열을 주고받는 기능 제공
public class Client {
 public static void main(String[] args) throws IOException {
 Socket clientSocket = null; // 서버와 연결할 소켓 객체
BufferedReader in = null; // 서버에서 받은 데이터를 읽는 입력 스트림
PrintWriter out = null; // 서버로 데이터를 보내는 출력 스트림
 final Scanner sc = new Scanner(System.in); // 사용자 입력 처리
 try {
// 서버에 연결(localhost, 포트 번호 5000)
 clientSocket = new Socket("172.27.48.1", 5000);
// 서버와 데이터를 주고받기 위한 스트림 생성
 out = new PrintWriter(clientSocket.getOutputStream()); // 서버로 데이터 출력
 in = new BufferedReader(new
InputStreamReader(clientSocket.getInputStream())); // 서버에서 데이터 입력
 String msg; // 메시지를 저장할 변수
//서버와의 통신 처리
while (true) {
//사용자 입력 처리
System.out.print("서버로 보낼 문자열을 입력하고 엔터키를 누르세요: ");
msg = sc.nextLine(); // 사용자로부터 문자열 입력받기
//"quit" 입력 시 연결 종료
if (msg.equalsIgnoreCase("quit")) {
out.println(msg); // 종료 메시지를 서버로 전송
out.flush(); // 출력 스트림 플러시
break; // 반복문 종료
}
//입력받은 메시지를 서버로 전송
out.println(msg); // 메시지 전송
out.flush(); // 출력 스트림 플러시
//서버에서 응답 메시지를 읽어와 출력
msg = in.readLine(); // 서버 응답 메시지 읽기
System.out.println("서버로부터 온 메시지: " + msg); // 서버 응답 출력
}
 } catch (IOException e) {
   // 통신 과정에서 발생한 예외 처리
    e.printStackTrace();
    } finally {
   // 리소스 정리: 스트림 및 소켓 닫기
   out.close(); // 출력 스트림 닫기
    clientSocket.close(); // 소켓 닫기
   }
   }
   }