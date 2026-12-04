package EXP_10;

import java.util.*;
class Student{
	String name,usn;
	int marks;
	
	Student(String name,String usn,int marks){
	this.name =name;
	this.usn =usn;
	this.marks = marks;
	}
}
public class Gradebook {
	public static void main(String[]args) {	
		ArrayList<Student> list = new ArrayList<>();
		list.add(new Student("Arfat","405",99));
		list.add(new Student("Nancy","406",89));
		list.add(new Student("zoro","407",77));
		list.add(new Student("raj","408",66));
		list.add(new Student("daanish","409",57));
		
		
		list.sort((s1,s2)-> s1.marks -s2.marks);
		
		System.out.println("Sorted Students marks");
		
		System.out.println("USN\tName\tmarks");
		Iterator<Student> it =list.iterator();
		while(it.hasNext()) {
			Student s = it.next();
			System.out.println(s.usn +"\t"+s.name+"\t"+s.marks);
		}
		HashMap<Integer,String> grades = new HashMap<>();
		grades.put(01,"A++");
		grades.put(02, "B+");
		grades.put(03, "B");
		grades.put(04,"B");
		grades.put(05, "C");
		
		System.out.println("Grades of 03 "+grades.get(03));
		System.out.println("after the updting\n");
		grades.put(03, "A++");
		
		
		System.out.println("-----All grades----");
		System.out.println("Roll\tGrade");
		for (Map.Entry<Integer,String> e: grades.entrySet()) {
			System.out.println(e.getKey() + "\t" + e.getValue());		}
		
	}
}
