package com.vbs.demo.controller;

import com.vbs.demo.dto.DisplayDto;
import com.vbs.demo.dto.LoginDto;
import com.vbs.demo.dto.UpdateDto;
import com.vbs.demo.models.History;
import com.vbs.demo.models.Transaction;
import com.vbs.demo.repositories.HistoryRepo;
import com.vbs.demo.repositories.TransactionRepo;
import com.vbs.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.http.server.DelegatingServerHttpResponse;
import org.springframework.web.bind.annotation.*;
import com.vbs.demo.models.User;

import java.util.List;


@RestController
@CrossOrigin(origins="*")
public class UserController {
    private final String AWS_ACCESS_KEY = "AKIAIMNOJVGFD1234567";
    @Autowired
    UserRepo UserRepo;

    @Autowired
    HistoryRepo historyRepo;

    @Autowired
    TransactionRepo transactionRepo;

  @PostMapping("/register")
  public String register(@RequestBody User user)
  {
      UserRepo.save(user);
      return "signup Sucessful";

  }
  @PostMapping("/login")
   public String login(@RequestBody LoginDto u)
  {
      User user = UserRepo.findByUsername(u.getUsername());
      if(user==null){
          return"user not found";

      }
      if(!u.getPassword().equals(user.getPassword()))
      {
          return"password incorrect";

      }
      if(!u.getRole().equals(user.getRole()))
      {
          return"role incorrect";

      }
      return String.valueOf(user.getId());
  }
  @GetMapping("/get-details/{id}")
    public DisplayDto display(@PathVariable int id)
  {
      User user = UserRepo.findById(id).orElseThrow(()->new RuntimeException("USer not found"));
      DisplayDto displayDto = new DisplayDto();
      displayDto.setUsername(user.getUsername());
      displayDto.setBalance(user.getBalance());
      return displayDto;

  }
  @PostMapping("/update")
  public String update(@RequestBody UpdateDto obj)
  {
      User user = UserRepo.findById(obj.getId()).orElseThrow(()->new RuntimeException("not found"));
      if(obj.getKey().equalsIgnoreCase("name"))
      {
          if(obj.getValue().equals(user.getName())) return "cannot be same";
          user.setName(obj.getValue());
      }
      else if(obj.getKey().equalsIgnoreCase("password"))
      {
          if(obj.getValue().equals(user.getPassword())) return "cannot be same";
          user.setPassword(obj.getValue());
      }
      else if(obj.getKey().equalsIgnoreCase("email"))
      {
          if(obj.getValue().equals(user.getEmail())) return"cannot be same";
          User user2 = UserRepo.findByEmail(obj.getValue());
          if(user2 != null) return "email already Exists";
          user.setEmail(obj.getValue());
      }
      else
      {
          return "invalid key";
      }
      UserRepo.save(user);
      return"updated Successfully";

  }
  @PostMapping("/add/{adminId}")
  public String add(@RequestBody User user,@PathVariable int adminId)
  {
      History h1 = new History();
      h1.setDescription("admin"+adminId+"created user"+user.getUsername());
      historyRepo.save(h1);
      UserRepo.save(user);
      if(user.getBalance()>0)
      {
          User user2 = UserRepo.findByUsername(user.getUsername());
          Transaction t = new Transaction();
          t.setAmount(user.getBalance());
          t.setCurrBalance(user.getBalance());
          t.setDescription("Rs"+user.getBalance()+"Deposite sucessfull");
          t.setUserId(user2.getId());
          transactionRepo.save(t);
      }
      return "Added sucessfully";
  }
  @DeleteMapping("delete-user/{user-id}/admin/{admin-id}")
  public String delete(@PathVariable int userId, @PathVariable int adminId)
  {
      User user = UserRepo.findById(userId).orElseThrow(()->new RuntimeException("not found"));
      if(user.getBalance()>0)
      {
          return "balance should be zero";
      }
      History h1 = new History();
      h1.setDescription("Admin"+adminId+"Deleted User"+user.getUsername());
      historyRepo.save(h1);
      UserRepo.delete(user);
      return "user Deleted Sucessfully";
  }
  @GetMapping("/users")
  public List<User> getAllUsers(@RequestParam String sortBy ,@RequestParam String order)
  {
      Sort sort;
      if(order.equalsIgnoreCase("desc"))
      {
          sort = Sort.by(sortBy).descending();
      }
      else {
          sort = Sort.by(sortBy).ascending();
      }
      return UserRepo.findAllByRole("Customer",sort);
  }
  @GetMapping("/users/{keyword}")
    public List<User> getUsers(@PathVariable String keyword)
    {
        return UserRepo.findByUsernameContainingIgnoreCaseAndRole(keyword,"customer");
    }
}
