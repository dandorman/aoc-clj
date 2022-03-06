(ns aoc.y2020.d14-test
  (:require [aoc.y2020.d14 :refer [part-1 part-2]]
            [aoc.y2020.test-utils :refer [day-lines]]
            [clojure.test :refer :all]))

(deftest part-1-test
  (testing "example input"
    (let [input ["mask = XXXXXXXXXXXXXXXXXXXXXXXXXXXXX1XXXX0X"
                 "mem[8] = 11"
                 "mem[7] = 101"
                 "mem[8] = 0"]]
      (is (= 165 (part-1 input)))))
  (testing "input"
    (is (= 9967721333886 (part-1 (day-lines 14))))))

(deftest part-2-test
  (testing "example input"
    (let [input ["mask = 000000000000000000000000000000X1001X"
                 "mem[42] = 100"
                 "mask = 00000000000000000000000000000000X0XX"
                 "mem[26] = 1"]]
      (is (= 208 (part-2 input)))))
  (testing "input"
    (is (= 4355897790573 (part-2 (day-lines 14))))))
