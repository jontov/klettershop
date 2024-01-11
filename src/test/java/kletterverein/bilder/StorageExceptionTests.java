package kletterverein.bilder;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class StorageExceptionTests {
      @Test
      void KonstruktorTestWithMessage(){
            StorageException e = new StorageException("test");
            assertEquals("test", e.getMessage());
      }

      @Test
      void KonstruktorTestWithBoth(){
            StorageException e = new StorageException("test", new Throwable("throwMessage"));
            assertEquals("test", e.getMessage());
            assertEquals("throwMessage", e.getCause().getMessage());
      }
}
