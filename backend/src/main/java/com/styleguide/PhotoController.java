package com.styleguide;
import java.security.Principal;
import java.io.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.*;
import org.springframework.web.server.ResponseStatusException;
@RestController @RequestMapping("/api/profile/photos")
public class PhotoController {
 private final JdbcTemplate db;
 public PhotoController(JdbcTemplate db){this.db=db;}
 private void pose(String pose){if(!pose.equals("front")&&!pose.equals("side"))throw new ResponseStatusException(HttpStatus.BAD_REQUEST);}
 @PutMapping("/{pose}") @ResponseStatus(HttpStatus.NO_CONTENT)
 public void upload(Principal user,@PathVariable String pose,@RequestParam MultipartFile photo,@RequestParam boolean consent) throws IOException {
 pose(pose);if(!consent||photo.isEmpty()||photo.getSize()>8_000_000)throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
 BufferedImage image;
 try(var input=ImageIO.createImageInputStream(photo.getInputStream())){
 if(input==null)throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
 var readers=ImageIO.getImageReaders(input);if(!readers.hasNext())throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
 ImageReader reader=readers.next();
 try{reader.setInput(input,true,true);String format=reader.getFormatName();if(!format.equalsIgnoreCase("jpeg")&&!format.equalsIgnoreCase("png"))throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
 int w=reader.getWidth(0),h=reader.getHeight(0);if(w<100||h<100||(long)w*h>16_000_000)throw new ResponseStatusException(HttpStatus.BAD_REQUEST);image=reader.read(0);}finally{reader.dispose();}
 }
 var rgb=new BufferedImage(image.getWidth(),image.getHeight(),BufferedImage.TYPE_INT_RGB);var g=rgb.createGraphics();g.setColor(java.awt.Color.WHITE);g.fillRect(0,0,rgb.getWidth(),rgb.getHeight());g.drawImage(image,0,0,null);g.dispose();
 var out=new ByteArrayOutputStream();ImageIO.write(rgb,"jpeg",out);if(out.size()>8_000_000)throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
 db.update("INSERT INTO profile_photos(account_id,pose,data) SELECT id,?,? FROM accounts WHERE email=? ON CONFLICT(account_id,pose) DO UPDATE SET data=EXCLUDED.data",pose,out.toByteArray(),user.getName());
 }
 @GetMapping("/{pose}") public ResponseEntity<byte[]> get(Principal user,@PathVariable String pose){pose(pose);return db.query("SELECT data FROM profile_photos JOIN accounts ON accounts.id=account_id WHERE email=? AND pose=?",(r,n)->r.getBytes(1),user.getName(),pose).stream().findFirst().map(b->ResponseEntity.ok().cacheControl(CacheControl.noStore()).contentType(MediaType.IMAGE_JPEG).body(b)).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));}
 @DeleteMapping("/{pose}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(Principal user,@PathVariable String pose){pose(pose);db.update("DELETE FROM profile_photos WHERE pose=? AND account_id=(SELECT id FROM accounts WHERE email=?)",pose,user.getName());}
}