package com.employee.data.analyser.service;

import java.util.List;
import java.util.stream.Collectors;

import com.employee.data.analyzer.model.Contractemployee;
import com.employee.data.analyzer.model.Employee;
import com.employee.data.analyzer.model.EmployeeNotFoundException;
import com.employee.data.analyzer.model.FullTimeEmployee;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class EmployeeManager {
	
	List<Employee> employees = new ArrayList<Employee>();
	HashMap<Integer, Employee> employeeById = new HashMap<>();
	
	//CRUD OPERATIONS
	
	public void add(Employee e) {
		if(employeeById.containsKey(e.getEmployeeID()))
			throw new IllegalArgumentException("Employee Id already exists..."+e.getEmployeeID());
		employees.add(e);
		employeeById.put(e.getEmployeeID(), e);
	}
	
	public void removeById(int id) throws EmployeeNotFoundException{
		Employee e = employeeById.remove(id);
		if(e == null) 
			throw new EmployeeNotFoundException("No Employee with Id: "+id);
		employees.remove(e);
	}
	
	public Employee findById(int id) throws EmployeeNotFoundException {
		
		Employee e = employeeById.get(id);
		if(e==null)
			throw new EmployeeNotFoundException("No Employee with Id: "+id);
		return e;
	}
	
	public List<Employee> findAll (){
		return Collections.unmodifiableList(employees);
	}
	
	//Stream API
	
	//Filtering
	public List<Employee> filterByRole(String Role){
		return employees.stream().filter(e -> e.getRole().equalsIgnoreCase(Role)).collect(Collectors.toList());
	}
	
	//Mapping -Full list of specific thing
	public List<String> getAllEmails(){
		return employees.stream().map(Employee::getEmail).collect(Collectors.toList());
	}
	
	//Sum or Reduction
	public double totalPayroll() {
		return employees.stream().mapToDouble(Employee::getSalary).sum();
	}
	
	public Optional<Employee> highestPaid(){
		return employees.stream().max(Comparator.comparingDouble(Employee::getSalary));
	}
	
	//Sorting
	public List<Employee> sortByDescSalary(){
		return employees.stream().sorted(Comparator.comparingDouble(Employee::getSalary).reversed()).collect(Collectors.toList());
	}
	
	//Grouping: counting
	public Map<String, Long> countByRole(){
		return employees.stream().collect(Collectors.groupingBy(Employee::getRole, Collectors.counting()));
	}
	
	//Grouping: average salary per role
	//:: -> Method reference
	public Map<String, Double> averageSalaryByRole(){
		return employees.stream().collect(Collectors.groupingBy(Employee::getRole, Collectors.averagingDouble(Employee::getSalary)));
	}
	
	//CSV Loader
	public void loadFromCSV (Path path) throws IOException{
		
		try (BufferedReader br = Files.newBufferedReader(path))
		{
			String line;
			int lineNo =0;
			while ((line =br.readLine()) != null) {
				lineNo++;
				if(lineNo ==1)
					continue;
				String[]p = line.split(",");
				String type = p[0];
				int employeeID = Integer.parseInt(p[1]);
				String name = p[2];
				String email = p[3];
				String role = p[4];
				String domain = p[5];
				double salary = Double.parseDouble(p[6]);
				
				if(type.equals("FULL-TIME")) {
					double benefits = Double.parseDouble(p[7]);
					add( new FullTimeEmployee(type,employeeID,name,email,role,domain,salary,benefits));
				}
				else if(type.equals("CONTRACTOR")) {
					double hourlyRate = Double.parseDouble(p[7]);
					add(new Contractemployee(type,employeeID,name,email,role,domain,salary,hourlyRate));
				}	
			}
		}
		
	}
	
		public void saveReport(Path path, String report) throws IOException {
		    // 1) Ensure parent directories exist
		    Path parent = path.getParent();
		    if (parent != null) {
		        Files.createDirectories(parent); // creates if not exists
		    }
		    // 2) Write the file (overwrites if exists)
		    Files.writeString(path, report);
		}
	
		private static String escape(String s) {
		    if (s == null) return "";
		    String out = s.replace("\"", "\\\"");
		    if (out.contains(",") || out.contains("\"")) {
		        return "\"" + out + "\"";
		    }
		    return out;
		}
	
	public void saveToCsv(Path path) throws IOException {
	    Path parent = path.getParent();
	    if (parent != null) {
	        Files.createDirectories(parent);
	    }
	    try (BufferedWriter bw = Files.newBufferedWriter(path)) {
	        bw.write("type,id,name,email,department,salary,extra");
	        bw.newLine();
	        for (Employee e : employees) {
	            if (e instanceof FullTimeEmployee fte) {
	                bw.write(String.format("%s,%d,%s,%s,%s,%.2f,%s",
	                        fte.getType(), fte.getEmployeeID(), escape(fte.getName()),
	                        fte.getEmail(), fte.getRole(), fte.getSalary(),
	                        fte.getBonuses()));
	            } else if (e instanceof Contractemployee c) {
	                bw.write(String.format("%s,%d,%s,%s,%s,%.2f,%.2f",
	                        c.getType(), c.getEmployeeID(), escape(c.getName()),
	                        c.getEmail(), c.getRole(), c.getSalary(),
	                        c.getHourlyRate()));
	            } else {
	                bw.write(String.format("%s,%d,%s,%s,%s,%.2f,",
	                        e.getType(), e.getEmployeeID(), escape(e.getName()),
	                        e.getEmail(), e.getRole(), e.getSalary()));
	            }
	            bw.newLine();
	        }
	    }
	}

}
