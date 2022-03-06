(ns aoc.y2020.d13-test
  (:require [aoc.y2020.d13 :refer [part-1 part-2]]
            [aoc.y2020.test-utils :refer [day-lines]]
            [clojure.test :refer :all]))

(deftest part-1-test
  (testing "example input"
    (is (= 295 (part-1 ["939" "7,13,x,x,59,x,31,19"]))))
  (testing "input"
    (is (= 4782 (part-1 (day-lines 13))))))

(deftest part-2-test
  (testing "example input"
    (are [output input] (= output (part-2 input))
         1068781 [nil "7,13,x,x,59,x,31,19"]
         3417 [nil "17,x,13,19"]
         754018 [nil "67,7,59,61"]
         779210 [nil "67,x,7,59,61"]
         1261476 [nil "67,7,x,59,61"]
         1202161486 [nil "1789,37,47,1889"]))
  (testing "input"
    (is (= 1118684865113056 (part-2 (day-lines 13))))))
