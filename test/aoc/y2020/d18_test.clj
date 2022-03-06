(ns aoc.y2020.d18-test
  (:require [aoc.y2020.d18 :refer [part-1 part-2]]
            [aoc.y2020.test-utils :refer [day-lines]]
            [clojure.test :refer [are deftest is testing]]))

(deftest part-1-test
  (testing "examples"
    (are [result expr] (= result (part-1 [expr]))
         71 "1 + 2 * 3 + 4 * 5 + 6"
         51 "1 + (2 * 3) + (4 * (5 + 6))"
         26 "2 * 3 + (4 * 5)"
         12240 "5 * 9 * (7 * 3 * 3 + 9 * 3 + (8 + 6 * 4))"
         13632 "((2 + 4 * 9) * (6 + 9 * 8 + 6) + 6) + 2 + 4 * 2"))
  (testing "input"
    (is (= 5019432542701 (part-1 (day-lines 18))))))

(deftest part-2-test
  (testing "examples"
    (are [result expr] (= result (part-2 [expr]))
         231 "1 + 2 * 3 + 4 * 5 + 6"
         51 "1 + (2 * 3) + (4 * (5 + 6))"
         46 "2 * 3 + (4 * 5)"
         669060 "5 * 9 * (7 * 3 * 3 + 9 * 3 + (8 + 6 * 4))"
         23340 "((2 + 4 * 9) * (6 + 9 * 8 + 6) + 6) + 2 + 4 * 2"))
  (testing "input"
    (is (= 70518821989947 (part-2 (day-lines 18))))))
