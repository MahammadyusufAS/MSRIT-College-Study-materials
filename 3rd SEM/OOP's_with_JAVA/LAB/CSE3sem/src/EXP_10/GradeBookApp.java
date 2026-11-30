package EXP_10;
import java.util.*;
class Student{
	String name,usn;
	int marks;
	
	Student(String name,String usn,int marks){
		this.name =name;
		this.usn=usn;
		this.marks =marks;
	}
}
public class GradeBookApp {
	public static void main(String[]args) {
		ArrayList<Student> list = new ArrayList<>();
		
		list.add(new Student("Arfat","1MS26CI01",79));
		list.add(new Student("Nancy","1MS26CI02",100));
		list.add(new Student("Riddhi","1MS26CI03",29));
		list.add(new Student("Shria","1MS26CI04",86));
		list.add(new Student("Danish","1MS26CI05",56));
	
		list.sort((s1,s2) -> s2.marks - s1.marks);
		
		
		System.out.println("USN\tName\tMarks");
		//itrration
		Iterator<Student> it = list.iterator();
		while(it.hasNext()) {
			Student s = it.next();
			System.out.println(s.usn +"\t"+s.name+"\t"+s.marks);
		}
			
			HashMap<Integer,String> grades =new HashMap<>();
				grades.put(01,"B+");
				grades.put(02, "A+++");
				grades.put(03,"E");
				grades.put(04, "A+");
				grades.put(05, "E");
				
				
				System.out.println("\nThe grade of ROll 03 :"+grades.get(03));
				
				grades.put(03, "F++");
				System.out.println("Updated Grade of Roll 03 :"+grades.get(03));
				System.out.println("ROll\tGrades");
				for (Map.Entry<Integer, String> e : grades.entrySet()) {
					System.out.println(e.getKey()+"\t"+e.getValue());
				}
	
}
}