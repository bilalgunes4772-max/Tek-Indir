package com.tekindir.mobile;
import org.junit.Test;
import static org.junit.Assert.*;
public class LinksTest {
 @Test public void validLinks(){assertTrue(Links.valid("https://www.youtube.com/watch?v=abc"));assertTrue(Links.valid("https://youtube.com/shorts/abc"));assertTrue(Links.valid("https://youtu.be/abc"));}
 @Test public void invalidLinks(){assertFalse(Links.valid("https://youtube.com.evil.test/watch"));assertFalse(Links.valid("http://youtube.com/watch"));assertFalse(Links.valid("https://youtube.com@evil.test/"));assertFalse(Links.valid("invalid"));}
}