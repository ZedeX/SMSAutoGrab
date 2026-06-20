# Add project specific ProGuard rules here.
-keepclassmembers class com.smscodereader.receiver.SmsReceiver {
    public void onReceive(android.content.Context, android.content.Intent);
}
-keepclassmembers class com.smscodereader.service.** {
    public *;
}
