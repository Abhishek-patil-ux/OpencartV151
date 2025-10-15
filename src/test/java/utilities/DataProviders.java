package utilities;

import java.io.IOException;

import org.testng.annotations.DataProvider;

public class DataProviders {

    // DataProvider to fetch Login data from Excel
    @DataProvider(name = "LoginData")
    public String[][] getData() throws IOException {
        
        String path =  ".\\testData\\Opencart_LoginData.xlsx"; // Excel file path
        
        ExcelUtility xlutil = new ExcelUtility(path); // Using the ExcelUtility we created

        int totalrows = xlutil.getRowCount("Sheet1");
        int totalcols = xlutil.getCellCount("Sheet1",1);

        String logindata[][] = new String[totalrows][totalcols];

        // Loop through Excel and fetch data
        for (int i = 1; i <= totalrows; i++) {  // start from row 1, skipping header
            for (int j = 0; j < totalcols; j++) {
                logindata[i - 1][j] = xlutil.getCellData("Sheet1", i, j);
            }
        }

        return logindata;
    }
}

//Data provider 2
