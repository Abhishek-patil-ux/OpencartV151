package utilities;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import testBase.BaseClass;

public class ExtentReportManager implements ITestListener {

    public  ExtentSparkReporter sparkReporter;
    public ExtentReports extent;
   public ExtentTest test;
    
   String repName;
   
  
    public void onStart(ITestContext context)
    {
        String timeStamp = new SimpleDateFormat("yyyy.MM.dd.HH.mm.ss").format(new Date());
        
        repName = "Test-Report-" + timeStamp + ".html";

        sparkReporter = new ExtentSparkReporter(".\\reports\\"+repName);     //specify the location of the file
        
        sparkReporter.config().setDocumentTitle("opencart Automation Report");
        sparkReporter.config().setReportName("opencart Functional Testing");
        sparkReporter.config().setTheme(Theme.DARK);

        extent = new ExtentReports();
        extent.attachReporter(sparkReporter);

        // Add system info
        extent.setSystemInfo("Application", "Opencart");
        extent.setSystemInfo("Module", "Admin");
        extent.setSystemInfo("Sub Module", "Customers");
        extent.setSystemInfo("User Name", System.getProperty("user.name"));
        extent.setSystemInfo("Environment", "QA");
    
        String os= context.getCurrentXmlTest().getParameter("os");
        extent.setSystemInfo("Operating System", os);
        
        String browser=context.getCurrentXmlTest().getParameter("browser");
        extent.setSystemInfo("Browser", browser);
        
        List<String>includedGroups=context.getCurrentXmlTest().getIncludedGroups();
        if(!includedGroups.isEmpty())
        {
        
        	extent.setSystemInfo("Groups", includedGroups.toString());
        
        }  
     }
    

    public void onTestSuccess(ITestResult result) {
    	test=extent.createTest(result.getTestClass().getName());
    	test.assignCategory(result.getMethod().getGroups());          //to display groups in the report
        test.log(Status.PASS, result.getName()+ "  got successfully executed");
    }

   
    public void onTestFailure(ITestResult result) {
    	
    	test=extent.createTest(result.getTestClass().getName());
    	test.assignCategory(result.getMethod().getGroups());
    	
        test.log(Status.FAIL, result.getMethod().getMethodName() + "got failed");
        test.log(Status.INFO, result.getThrowable().getMessage());

        try {
            String imgPath = new BaseClass().captureScreen(result.getName());
            test.addScreenCaptureFromPath(imgPath);
        } catch (IOException e1) {
            e1.printStackTrace();
        }
    }

 
    public void onTestSkipped(ITestResult result) {
    	
    	test=extent.createTest(result.getTestClass().getName());
    	test.assignCategory(result.getMethod().getGroups());
    	
        test.log(Status.SKIP, result.getName() + "got skipped");
        test.log(Status.INFO, result.getThrowable().getMessage());
    }

   
    public void onFinish(ITestContext context) {
        extent.flush();
        
        //This code is to open the report automatically
        String pathOfExtentReport = System.getProperty("user.dir")+"\\reports\\"+repName;
        File extentReport= new File(pathOfExtentReport);
        
        try {
        	Desktop.getDesktop().browse(extentReport.toURI());
        }catch (Exception e) {
        	e.printStackTrace();
		}
    
       /*
        try {
            URL url = new URL("file:///" + System.getProperty("user.dir")+"\\reports\\"+repName);

            ImageHtmlEmail email = new ImageHtmlEmail();
            email.setDataSourceResolver(new DataSourceUrlResolver(url));

            email.setHostName("smtp.gmailemail.com");   // Gmail SMTP
            email.setSmtpPort(465);
            email.setAuthenticator(new DefaultAuthenticator("yourEmail@gmail.com", "yourPassword"));
            email.setSSLOnConnect(true);

            email.setFrom("yourEmail@gmail.com", "opencart Automation Report"); // Sender
            email.setSubject("opencart Test Execution Results");
            email.setMsg("Hi Team,\n\nPlease find the attached Extent Report for the latest test execution.\n\nThanks,\nAutomation Team");

            // Receiver(s)
            email.addTo("receiverEmail@gmail.com");

            // Attach the report
            email.attach(url, "Extent Report", "Please check the attached report...");

            email.send();
            System.out.println("✅ Report emailed successfully!");
        } catch (EmailException | IOException e) {
            e.printStackTrace();
        }
        */
    }
}
