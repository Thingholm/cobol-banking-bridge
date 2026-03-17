       IDENTIFICATION DIVISION.
       PROGRAM-ID. ACCOUNT-STATEMENT.
       AUTHOR. Rasmus Thingholm.

       ENVIRONMENT DIVISION.
       INPUT-OUTPUT SECTION.
       FILE-CONTROL.
           SELECT TRANS-FILE ASSIGN TO DYNAMIC WS-FILENAME
              ORGANIZATION IS LINE SEQUENTIAL.

       DATA DIVISION.
       FILE SECTION.
       FD TRANS-FILE.
       01 TRANS-RECORD.
         05 TR-DATE        PIC X(10).
         05 FILLER         PIC X.
         05 TR-TYPE        PIC X(10).
         05 FILLER         PIC X.
         05 TR-AMOUNT      PIC S9(11)V99.
         05 FILLER         PIC X.
         05 TR-DESCRIPTION PIC X(20).

       WORKING-STORAGE SECTION.
         01 WS-FILENAME            PIC X(100)              VALUE SPACES.
         01 WS-ACCOUNT-ID          PIC X(12)               VALUE SPACES.
         01 WS-OPENING-BALANCE     PIC S9(11)V99  COMP-3   VALUE ZERO.
         01 WS-CLOSING-BALANCE     PIC S9(11)V99  COMP-3   VALUE ZERO.
         01 WS-TOTAL-CREDITS       PIC S9(11)V99  COMP-3   VALUE ZERO.
         01 WS-TOTAL-DEBITS        PIC S9(11)V99  COMP-3   VALUE ZERO.
         01 WS-TRANS-COUNT         PIC 9(4)                VALUE ZERO.
         01 WS-EOF                 PIC X                   VALUE 'N'.
            88 END-OF-FILE         VALUE 'Y'.

         01 WS-STATUS              PIC X(20)               VALUE SPACES.
            88 STATUS-OK           VALUE 'OK'.
            88 STATUS-INVALID-FILE VALUE 'INVALID-FILE'.
            88 STATUS-EMPTY-FILE   VALUE 'EMPTY-FILE'.

         01 WS-DISPLAY-OPENING     PIC -9(11).99           VALUE ZERO.
         01 WS-DISPLAY-CLOSING     PIC -9(11).99           VALUE ZERO.
         01 WS-DISPLAY-CREDITS     PIC -9(11).99           VALUE ZERO.
         01 WS-DISPLAY-DEBITS      PIC -9(11).99           VALUE ZERO.
        
       PROCEDURE DIVISION.
       MAIN.
           ACCEPT WS-FILENAME.
           ACCEPT WS-OPENING-BALANCE.

           PERFORM VALIDATE-INPUT.

           IF WS-STATUS = SPACES
              MOVE WS-OPENING-BALANCE TO WS-CLOSING-BALANCE
              OPEN INPUT TRANS-FILE
              PERFORM PROCESS-FILE
              CLOSE TRANS-FILE
           END-IF.

           PERFORM DISPLAY-RESULT.
           STOP RUN.

       VALIDATE-INPUT.
           IF WS-FILENAME = SPACES
              SET STATUS-INVALID-FILE TO TRUE
              MOVE 16 TO RETURN-CODE
           END-IF.

       PROCESS-FILE.
           PERFORM UNTIL END-OF-FILE
              READ TRANS-FILE
                 AT END
                    MOVE 'Y' TO WS-EOF
                 NOT AT END
                    PERFORM PROCESS-RECORD
              END-READ
           END-PERFORM.

           IF WS-TRANS-COUNT = ZERO
              SET STATUS-EMPTY-FILE TO TRUE
           ELSE
              SET STATUS-OK TO TRUE
           END-IF.

       PROCESS-RECORD.
           ADD 1 TO WS-TRANS-COUNT.

           EVALUATE TR-TYPE
              WHEN 'CREDIT'
                 ADD TR-AMOUNT TO WS-CLOSING-BALANCE
                 ADD TR-AMOUNT TO WS-TOTAL-CREDITS
              WHEN 'DEBIT'
                 SUBTRACT TR-AMOUNT FROM WS-CLOSING-BALANCE
                 ADD TR-AMOUNT TO WS-TOTAL-DEBITS
              WHEN OTHER
                 CONTINUE
           END-EVALUATE.

       DISPLAY-RESULT.
           DISPLAY "STATUS:" WS-STATUS.

           IF STATUS-OK OR STATUS-EMPTY-FILE
              MOVE WS-OPENING-BALANCE TO WS-DISPLAY-OPENING
              MOVE WS-CLOSING-BALANCE TO WS-DISPLAY-CLOSING
              MOVE WS-TOTAL-CREDITS   TO WS-DISPLAY-CREDITS
              MOVE WS-TOTAL-DEBITS    TO WS-DISPLAY-DEBITS

              DISPLAY "OPENING-BALANCE:" WS-DISPLAY-OPENING
              DISPLAY "CLOSING-BALANCE:" WS-DISPLAY-CLOSING
              DISPLAY "TOTAL-CREDITS:"   WS-DISPLAY-CREDITS
              DISPLAY "TOTAL-DEBITS:"    WS-DISPLAY-DEBITS
              DISPLAY "TRANS-COUNT:"     WS-TRANS-COUNT
           END-IF.
