package com.employee.data.analyzer.model;

import java.util.function.DoubleUnaryOperator;

public class Employee {

	private String type;
	private int employeeID;
	private String name;
	private String email;
	private String role;
	private String domain;
	private double salary;
	
	public Employee(String type,int employeeID, String name, String email, String role, String domain, double salary) {
		super();
		this.type = type;
		this.employeeID = employeeID;
		this.name = name;
		this.email = email;
		this.role = role;
		this.domain = domain;
		this.salary = salary;
	}
	
	public String getType() {
		return type;
	}
	
	public void setType(String type) {
		this.type = type;
	}

	public int getEmployeeID() {
		return employeeID;
	}

	public void setEmployeeID(int employeeID) {
		this.employeeID = employeeID;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
	}

	public String getDomain() {
		return domain;
	}

	public void setDomain(String domain) {
		this.domain = domain;
	}

	public double getSalary() {
		return salary;
	}

	public void setSalary(double salary) {
		this.salary = salary;
	}
	
	public synchronized void updateSalary(DoubleUnaryOperator updater) {
		this.salary = updater.applyAsDouble(this.salary);
	}

	@Override
	public String toString() {
		return "Employee [type=" + type +", employeeID=" + employeeID + ", name=" + name + ", email=" + email + ", role=" + role
				+ ", domain=" + domain + ", salary=" + salary + "]";
	}
	
	
}
