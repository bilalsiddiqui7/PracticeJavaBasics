/*if we use the traditional arraylist while working in a multithreaded environment we will get
ConcurrentModificationException. In the below code, r2 is iterating over list using an enhanced for loop At the same time,
r1 modifies the same ArrayList. ArrayList is not thread-safe Modifying a collection while iterating
triggers ConcurrentModificationException
To avoid this instead of using ArrayList we can use CopyOnWriteArrayList*/

package com.practice.ConcurrentCollections;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

//public class ArrayListExample1
//{
//	public static void main(String[] args) throws InterruptedException
//	{
//		List<String> list = new ArrayList();
//		list.add("one");
//		list.add("two");
//		list.add("three");
//		list.add("four");
//		list.add("five");
//
//		Runnable r1 = () -> {
//			list.add("new value 1");
//			try
//			{
//				Thread.sleep(500);
//			}
//			catch (InterruptedException e)
//			{
//				e.printStackTrace();
//			}
//			list.add("new value 2");
//		};
//
//		Runnable r2 = () -> {
//			for (String s : list)
//			{
//				System.out.println(s);
//				try
//				{
//					Thread.sleep(1000);
//				}
//				catch (InterruptedException e)
//				{
//					e.printStackTrace();
//				}
//			}
//		};
//		Thread t1=new Thread(
//			r1);
//		Thread t2=new Thread(
//			r2);
//
//		t1.start();
//		t2.start();
//
//		t1.join();
//		t2.join();
//
//		System.out.println("------");
///*        Note : An uncaught exception in a thread only kills that thread, not the whole program.
//        Exception occurs in worker thread (t2)
//        Only that thread terminates
//        main continues after join()
//        Final System.out.println executes normally*/
//
//		for (String s : list)
//		{
//			System.out.println(s);
//		}
//	}
//}




public class ArrayListExample1
{
	public static void main(String[] args) throws InterruptedException
	{
		List<String> list = new CopyOnWriteArrayList();
		list.add("one");
		list.add("two");
		list.add("three");
		list.add("four");
		list.add("five");

		Runnable r1 = () -> {
			list.add("new value 1");
			try
			{
				Thread.sleep(500);
			}
			catch (InterruptedException e)
			{
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			list.add("new value 2");
		};

		Runnable r2 = () -> {
			for (String s : list)
			{
				System.out.println(s);
				try
				{
					Thread.sleep(1000);
				}
				catch (InterruptedException e)
				{
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}
		};

		Thread t1=new Thread(
			r1);
		Thread t2=new Thread(
			r2);

		t1.start();
		t2.start();

		t1.join();
		t2.join();

		System.out.println("______");
		for (String s : list)
		{
			System.out.println(s);
		}
	}
}

