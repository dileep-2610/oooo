package onoark.javaagent.bootstrap;

import com.google.gson.Gson;

import onoark.javaagent.requests.DatabaseMetaDataDto;

public class OnoArkAgentConfig {

	private static DriverName driverName;
	private static final String customMetaData;

	public static String getDriverClassNameIfNotPresent(String driverClassName) {
		if (driverClassName == null || driverClassName.isEmpty()) {
			if (driverName.equals(OnoArkAgentConfig.DriverName.MYSQL)) {
				driverClassName = "com.mysql.cj.jdbc.Driver";
			} else if (driverName.equals(OnoArkAgentConfig.DriverName.POSTGRESQL)) {
				driverClassName = "org.postgresql.Driver";
			}
		}

		return driverClassName;
	}

	public static void setDriverName(DriverName name) {
		DatabaseMetaDataDto.class.getClassLoader();
		driverName = name;
	}

	public static DatabaseMetaDataDto getDto() {
		return customMetaData != null ? createCustomMetaData() : new DatabaseMetaDataDto(driverName);
	}

	private static DatabaseMetaDataDto createCustomMetaData() {
		try {
			Gson gson = new Gson();
			return (DatabaseMetaDataDto) gson.fromJson(customMetaData, DatabaseMetaDataDto.class);
		} catch (Exception var1) {
			//SdkLogger.err("Error while updating database metadata from environment variable: " + var1.getMessage());
			return new DatabaseMetaDataDto(driverName);
		}
	}

	static {
		driverName = OnoArkAgentConfig.DriverName.POSTGRESQL;
		customMetaData = System.getenv("OA_DATABASE_META_DATA");
	}

	public static enum DriverName {
		MYSQL, POSTGRESQL;
	}

}
