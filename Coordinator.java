package cn.local.intern;
// Future backend contract. The first build runs only the local coordinator.
// Implementations must serialize acquisition per account and local calendar day.
public interface Coordinator {
 enum Result { ACQUIRED, ALREADY_DONE, UNKNOWN, BUSY }
 Result acquire(String accountId,String localDay,String attemptId);
 void finish(String attemptId,boolean confirmed);
 // Do not release an uncertain submission until platform records have been reconciled.
}
