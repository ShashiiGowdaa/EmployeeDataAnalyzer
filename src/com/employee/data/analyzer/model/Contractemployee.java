package com.employee.data.analyzer.model;

public class Contractemployee extends Employee{

	private double hourlyRate; 
	
	public Contractemployee(String type, int employeeID, String name, String email, String role, String domain, double salary, double hourlyRate) {
		
		super(type, employeeID, name, email, role, domain, salary);
		this.hourlyRate = hourlyRate;
	}

	public double getHourlyRate() {
		return hourlyRate;
	}

	public void setHourlyRate(double hourlyRate) {
		this.hourlyRate = hourlyRate;
	}
	

}
