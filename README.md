# Online Retrieval (OR) Order management (Root)

## Flyway Versioning

Flyway scripts are versioned based on the following:
1) If the feature developed will be released in a mayor release (main branch), the script should have the latest version (e.g. v.0.1.XX)
2) If the feature developed will be released end of sprint, the script should have the latest version minus one (e.g. v.0.0.XX)
3) After each mayor release, a new version is introduced (e.g. v.0.2.XX)

# Online Retrieval (OR) Order management (RPA)

## Local Chrome Driver setup:

1) Open Google Chrome browser and check current version (**Chrome -> Settings -> About Chrome -> Version
   ${chromeVersion}**)
2) Open **https://chromedriver.chromium.org/downloads** and find driver version that matches your ${chromeVersion}
3) Download **chromedriver.exe** and save in project folder

> Note: *Update **application.yml** `driver.chrome-driver` property if required*

4) Open **Driver**.class and update as below:

> Note: *Update **application.yml** `driver.options` if required (comment proxy option)*

```java
System.setProperty("webdriver.chrome.driver",
        System.getProperty("user.dir")+property.getChromedriver());
        var chromeOptions=new ChromeOptions();
        chromeOptions.addArguments(
        //                "--headless",
        property.getOptions());
        webDriver=new ChromeDriver(chromeOptions);
        //        webDriver = new RemoteWebDriver(
        //                new URL(property.getUrl()),
        //                chromeOptions);
        webDriver.manage()
        .timeouts()
        .implicitlyWait(Duration.ofSeconds(20));
```'

