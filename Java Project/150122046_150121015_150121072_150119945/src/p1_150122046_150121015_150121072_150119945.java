import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;


public class p1_150122046_150121015_150121072_150119945 {
    public static void main(String[] args) throws IOException {
        String inputFileName = args[0];
        String endianType = args[1];
        String byteSize = args[2];

        //object instantiation
        Operations op = new Operations();
        Scanner input = new Scanner(System.in);

        ArrayList<String> arrayList = new ArrayList<String>();
        File file = new File(inputFileName);

        try {
            Scanner scanner = new Scanner(file);
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                arrayList.add(line);
            }
            scanner.close();
        } catch (FileNotFoundException e) {
            System.out.println("File couldn't found: " + e.getMessage());
        }
        op.createFile();
        FileWriter myWriter = new FileWriter("output.txt");
        for (String iLine : arrayList) {
            boolean isFloat = false;
            boolean isUnsigned = false;
            boolean isSigned = true;
            int index = 0;
            for (int j = 0; j < iLine.length(); j++) {
                if (iLine.charAt(j) == '.') {
                    isFloat = true;
                    isSigned = false;
                    index = j;
                    break;
                } else if (iLine.charAt(j) == 'u') {
                    isUnsigned = true;
                    isSigned = false;
                    index = j;
                    break;
                } else {
                    continue;
                }
            }

            if (isFloat) {
                myWriter.write(op.floatOps(iLine, index, endianType, byteSize));
            }

            else if (isUnsigned) {
                myWriter.write(op.unSignedOps(iLine.substring(0,index),endianType,byteSize));
            }

            else if (isSigned) {
                myWriter.write(op.turnToTwosComplement(iLine, endianType, byteSize));
            }
            if (iLine != arrayList.get(arrayList.size() - 1)) { // added not to add unnecessary new line for end of output.txt
                myWriter.write('\n');
            }
        }
        myWriter.close();
        input.close();
    }

}
class Operations{
    public String decToBinary(String input,String byteSize){
        String output = "";
        String result = "";

        //convert String input to int input
        int intInput = Integer.parseInt(input);
        while(intInput > 0){
            output += intInput%2;
            intInput /= 2;
        }
        for(int i =0;i < Integer.parseInt(byteSize)*8 - output.length(); i++){
            result += '0';
        }
        for(int i = output.length()-1; i >= 0; i--){
            result += output.charAt(i);
        }
        return result;
    }
    public String floatingIntPartToBinary(String input){
        String output = "";
        String result = "";

        //convert String input to int input
        int intInput = Integer.parseInt(input);
        while(intInput > 0){
            output += intInput % 2;
            intInput /= 2;
        }
        for(int i = output.length()-1; i >= 0; i--){
            result += output.charAt(i);
        }
        return result;
    }

    public String binaryToHex(String input){
        String result = "";
        String temp= "";
        int fractionSize = input.length()/4;

        for(int i = 0; i < fractionSize; i++){
            temp = input.substring(i * 4, i * 4 + 4);
            result += fractionToHex(temp);
        }
        return result;
    }
    public String fractionToHex(String input){
        int integer = 0;
        for(int i = 0; i < 4; i++){
            if(input.charAt(3-i) == '1'){
                integer += (int)(Math.pow(2,i));
            }
        }
        if(integer < 10){
            return (integer + "");
        }
        else{
            return ((char)('A'-10 +integer) + "");
        }
    }
    public String endianReader(String input, String endianType, String byteSize){
        String output = "";
        if(endianType.equals("b")){
            for(int i = 0; i < Integer.parseInt(byteSize); i++){
                output += input.substring(i*2, i*2+2);
                if(i < Integer.parseInt(byteSize)-1){
                    output += " ";
                }
            }
            return output;
        }
        for(int i = Integer.parseInt(byteSize)-1; i >=0; i--){
            output += input.substring(i*2, i*2+2);
            if(i > 0){
                output += " ";
            }
        }
        return output;
    }
    public String turnToTwosComplement(String input, String endianType, String byteSize){
        if(input.startsWith("-")){
            int intInput = Integer.parseInt(input.substring(1, input.length()));
            int absInput = Math.abs(intInput);
            String strInput = String.valueOf(absInput);
            String reverseOfPositive = "";
            String binaryOfPositive = decToBinary(strInput, byteSize);
            if(binaryOfPositive.charAt(binaryOfPositive.length()-1)=='1'){
                for(int i = 0; i < binaryOfPositive.length()-1; i++){
                    if(binaryOfPositive.charAt(i) == '0'){
                        reverseOfPositive += '1';
                    }
                    else{
                        reverseOfPositive += '0';
                    }
                }
                reverseOfPositive += '1';
                return signedOps(reverseOfPositive,endianType,byteSize);
            }
            else{
                for(int i = 0; i < binaryOfPositive.length(); i++){
                    if(binaryOfPositive.charAt(i) == '0'){
                        reverseOfPositive += '1';
                    }
                    else{
                        reverseOfPositive += '0';
                    }
                }
                int lastZeroIndex = reverseOfPositive.length();
                String negativeResult="";
                for(int i = reverseOfPositive.length()-1; i >= 0; i--){
                    if(binaryOfPositive.charAt(i) == '0'){
                        lastZeroIndex = i;
                        break;
                    }
                }
                negativeResult+= binaryOfPositive.substring(0, lastZeroIndex);
                for(int i = lastZeroIndex; i < binaryOfPositive.length(); i++){
                    if(binaryOfPositive.charAt(i) == '0'){
                        negativeResult += '1';
                    }
                    else{
                        negativeResult += '0';
                    }
                }
                return signedOps(negativeResult,endianType,byteSize);
            }
        }
        else{ // if number is positive
            return signedOps(decToBinary(input, byteSize),endianType,byteSize);
        }
    }
    public String floatingPoint(String input,int index,String byteSize){
        String output = "";
        String inputEdited = input;
        String fractionPart = "";
        String integerPart = "";
        if(input.charAt(0) == '-'){
            inputEdited = input.substring(1, input.length());
            output += "1";
            integerPart = inputEdited.substring(0,index - 1);
            fractionPart = inputEdited.substring(index, inputEdited.length());
        }
        else{
            output += "0";
            integerPart = inputEdited.substring(0,index);
            fractionPart = inputEdited.substring(index + 1 , inputEdited.length());
        }

        String binaryIntPart = floatingIntPartToBinary(integerPart);
        String binaryFracPart = decFractionToBinary(fractionPart,byteSize);
        //exp calc
        String basePart = basePart(binaryIntPart, byteSize);

        binaryFracPart = fracPartRoundAndDivide(binaryFracPart);
        output += basePart;
        int lastZeroIndex = binaryIntPart.lastIndexOf("0");
        if(!binaryFracPart.contains("0")){
            output += binaryIntPart.substring(1, lastZeroIndex);
            output += "1";
        }
        else{
            binaryIntPart =  binaryIntPart.substring(1,binaryIntPart.length());
            output += binaryIntPart + binaryFracPart.substring(0, binaryFracPart.lastIndexOf("0"));
            for(int i = binaryFracPart.lastIndexOf("0"); i< binaryFracPart.length()-1; i++){
                if(binaryFracPart.charAt(i)=='0'){
                    output+="1";
                }
                else{
                    output+="0";
                }
            }
        }
        if(output.length() < Integer.parseInt(byteSize)*8){
            while(output.length() != Integer.parseInt(byteSize)*8){
                output += "0";
            }
        }
        return output;
    }
    public String basePart(String binaryIntPart, String byteSize){
        int E;
        int bias;
        E = binaryIntPart.length()-1;
        int byteInt = Integer.parseInt(byteSize);
        bias = (int) Math.pow( 2, (2 * byteInt + 4) - 1) - 1;
        int exp = E + bias;
        String basePart = decToBinary(exp+"", String.valueOf(((byteInt + 2)/8)));
        return basePart;
    }
    public String fracPartRoundAndDivide (String fracPart){
        String result ="";
        int indexWillBeRounded = fracPart.length()/2;
        if(fracPart.equals("0")){
            return "0";
        }

        if(fracPart.charAt(indexWillBeRounded) == '1'){
            result += fracPart.substring(0, indexWillBeRounded - 1);
            result += "1";
        }
        else{
            result += fracPart.substring(0,indexWillBeRounded);
        }
        return result;
    }


    public static String decFractionToBinary(String fractionalPartStr, String byteSize) {
        String binary = "";
        double fractionalPart = Double.parseDouble("0." + fractionalPartStr);
        if (fractionalPart == 0.0){
            return "0";
        }
        int restrict = 2 * Integer.parseInt(byteSize) + 4;
        while (fractionalPart > 0) {
            if (binary.length() >= restrict) {
                return binary;
            }
            fractionalPart *= 2;
            if (fractionalPart >= 1) {
                binary += "1";
                fractionalPart -= 1;
            } else {
                binary += "0";
            }
        }
        return binary;
    }

    public void createFile(){
        try {
            File outputFile = new File("output.txt");
            if (outputFile.createNewFile()) {
              System.out.println("File created: " + outputFile.getName());
            } else {
              System.out.println("File already exists.");
            }
          } catch (IOException e) {
            System.out.println("An error occurred.");
            e.printStackTrace();
          }
    }
    public String unSignedOps(String input, String endianType, String byteSize){
        return endianReader(binaryToHex(decToBinary(input, byteSize)),endianType, byteSize);
    }
    public String signedOps(String binary, String endianType, String byteSize) {
        return endianReader(binaryToHex(binary),endianType, byteSize);
    }
    public String floatOps(String input,int index , String endianType, String byteSize){
        return endianReader((binaryToHex(floatingPoint(input, index, byteSize))),endianType, byteSize);
    }
}