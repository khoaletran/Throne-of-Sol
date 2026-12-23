package sol;
import java.util.*;
public class Campaign116Test{
 public static void main(String[] args){
  assert Campaign116.vote(List.of())==0;
  assert Campaign116.vote(List.of(1,1,0))==1;
  assert Campaign116.vote(List.of(1,0,0))==0;
  assert Campaign116.vote(List.of(1,0))==0;
  assert Campaign116.vote(List.of(3,2,2,0))==2;
  assert Campaign116.vote(List.of(9,9,8,8,0))==8;
  assert Campaign116.chapter(10)==1&&Campaign116.chapter(81)==9;
  System.out.println("campaign 116 OK");
 }
}