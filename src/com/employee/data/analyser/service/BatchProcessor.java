package com.employee.data.analyser.service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.DoubleUnaryOperator;

import com.employee.data.analyzer.model.Employee;

public class BatchProcessor {
	
	public void applyConcurrentSalaryUpdate(
			List<Employee> employees,  //List of employees
			int chunkSize, //assigning number of employees to each thread
			int threads, //thread pool size
			DoubleUnaryOperator updater //salary update function
			) throws InterruptedException // If interrupted when threads are waiting this exception is seen
	{
		if(employees.isEmpty()) return;
		
		ExecutorService pool = Executors.newFixedThreadPool(threads); //No.of threads = No. of thread pool 
		
		List<Callable<Void>> tasks = new ArrayList<>(); // For every chunk callable task is been created
		
		/* 
		 * start -> chuck index starts
		 * e -> chunck end
		 * EG: chunkSize = 1000 employees = 4500 chunks: (0-1000),(1000-2000),(2000-3000)...(4000-4500)
		 * */
		for(int start =0; start < employees.size(); start = start+chunkSize) {
			
			int s= start;
			int e = Math.min(start + chunkSize, employees.size());
			tasks.add(() -> {
				for(int i = s; i<e;i++)
				employees.get(i).updateSalary(updater);
				return null;
			});
			
		}
		
		/*
		 * invokeAll - Waits till all tasks are completed and gives future.
		 * g.get() If any tasks gets exception it's thrown as runtime exception
		 */
		
		try
		{
			List<Future<Void>> futures = pool.invokeAll(tasks);
			for(Future<Void> f: futures) {
				try {
					f.get();
				}
				catch(ExecutionException ex) {
					throw new RuntimeException(ex);
				}
			}
		}
		
		/*
		 * shutdown - After this no new tasks are taken
		 * awaitTermination - waits till 30secs and returns
		 */
		finally {
			
			pool.shutdown();
			pool.awaitTermination(30, TimeUnit.SECONDS);
			
		}
		
	}

}
