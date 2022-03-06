(ns aoc.y2020.d04-test
  (:require [aoc.y2020.d04 :refer [part-1 part-2]]
            [aoc.y2020.test-utils :refer [resource-lines]]
            [clojure.test :refer [deftest is testing]]))

(def example-input
  ["ecl:gry pid:860033327 eyr:2020 hcl:#fffffd"
   "byr:1937 iyr:2017 cid:147 hgt:183cm"
   ""
   "iyr:2013 ecl:amb cid:350 eyr:2023 pid:028048884"
   "hcl:#cfa07d byr:1929"
   ""
   "hcl:#ae17e1 iyr:2013"
   "eyr:2024"
   "ecl:brn pid:760753108 byr:1931"
   "hgt:179cm"
   ""
   "hcl:#cfa07d eyr:2025 pid:166559648"
   "iyr:2011 ecl:brn hgt:59in"])

(deftest part-1-test
  (testing "example input"
    (is (= 2 (part-1 example-input))))
  (testing "input file"
    (is (= 239 (part-1 (resource-lines "day-04.txt"))))))

(deftest part-2-test
  (testing "input file"
    (is (= 188 (part-2 (resource-lines "day-04.txt"))))))
