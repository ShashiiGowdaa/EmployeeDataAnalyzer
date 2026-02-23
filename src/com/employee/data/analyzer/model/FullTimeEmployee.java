package com.employee.data.analyzer.model;

public class FullTimeEmployee extends Employee{
	
	private double bonuses;

	public FullTimeEmployee(String type, int employeeID, String name, String email, String role, String domain, double salary, double bonuses) {
		
		super(type, employeeID, name, email, role, domain, salary);
		this.bonuses = bonuses;
	}

	public double getBonuses() {
		return bonuses;
	}

	public void setBonuses(double bonuses) {
		this.bonuses = bonuses;
	}
	
}
