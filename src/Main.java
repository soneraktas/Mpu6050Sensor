import com.pi4j.Pi4J;
import com.pi4j.context.Context;
import com.pi4j.io.i2c.I2C;
import com.pi4j.io.i2c.I2CConfig;

class Main {

    private static final int I2C_BUS = 1;
    private static final int MPU6050_ADDR = 0x68;

    // Register Adresleri
    private static final int PWR_MGMT_1 = 0x6B;
    private static final int ACCEL_XOUT_H = 0x3B;
    private static final int GYRO_XOUT_H = 0x43;


    void main() {
        System.out.println("i2c deneme");
        // Pi4J Context Başlatma
        Context pi4j = Pi4J.newAutoContext();

        // I2C Yapılandırması
        I2CConfig config = I2CConfig.newBuilder(pi4j)
                .id("MPU6050")
                .bus(I2C_BUS)
                .device(MPU6050_ADDR)
                .build();


        try (I2C mpu = pi4j.create(config)) {
            // Sensörü Uyku Modundan Çıkar (0x6B -> 0x00)
            mpu.writeRegister(PWR_MGMT_1, 0x00);
            Thread.sleep(100);

            System.out.println("MPU6050 Başlatıldı. Veriler okunuyor...\n");

            while (true) {
                // İvmeölçer (Accelerometer) Verileri
                short accelX = readWord2C(mpu, ACCEL_XOUT_H);
                short accelY = readWord2C(mpu, ACCEL_XOUT_H + 2);
                short accelZ = readWord2C(mpu, ACCEL_XOUT_H + 4);

                // Jiroskop (Gyroscope) Verileri
                short gyroX = readWord2C(mpu, GYRO_XOUT_H);
                short gyroY = readWord2C(mpu, GYRO_XOUT_H + 2);
                short gyroZ = readWord2C(mpu, GYRO_XOUT_H + 4);

                // Ölçekleme (Varsayılan: ±2g için 16384 LSB/g, ±250 deg/s için 131 LSB/deg/s)
                double ax = accelX / 16384.0;
                double ay = accelY / 16384.0;
                double az = accelZ / 16384.0;

                double gx = gyroX / 131.0;
                double gy = gyroY / 131.0;
                double gz = gyroZ / 131.0;

                System.out.printf("İvme (g): [X: %.2f, Y: %.2f, Z: %.2f] | Jiro (°/s): [X: %.2f, Y: %.2f, Z: %.2f]%n",
                        ax, ay, az, gx, gy, gz);

                Thread.sleep(200);
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            pi4j.shutdown();
        }//end finally

    }//end main metod

    // Yüksek ve Düşük byte verilerini birleştirip 16-bit işaretli değere dönüştürür
    private static short readWord2C(I2C i2c, int reg) {
        int high = i2c.readRegister(reg);
        int low = i2c.readRegister(reg + 1);
        return (short) ((high << 8) | low);
    }//end readWord2C

}//end class