(ns aoc.y2024.d17-test
  (:require [aoc.util :as u]
            [aoc.y2024.d17 :refer [part-1 part-2 run]]
            [clojure.test :refer [are deftest is]]))

(def input (u/input 2024 17))

(deftest run-test
  (let [base-computer {:a 0 :b 0 :c 0 :pointer 0 :output []}
        run-with (comp run (partial merge base-computer))]
    (is (= 1 (:b (run-with {:c 9 :program [2 6]}))))
    (is (= [0 1 2] (:output (run-with {:a 10 :program [5 0 5 1 5 4]}))))
    (is (= [[4 2 5 6 7 7 7 7 3 1 0] 0]
           ((juxt :output :a) (run-with {:a 2024 :program [0 1 5 4 3 0]}))))
    (is (= 26 (:b (run-with {:b 29 :program [1 7]}))))
    (is (= 44354 (:b (run-with {:b 2024 :c 43690 :program [4 0]}))))))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      (u/input 2024 17 "example1") "4,6,3,5,6,3,5,2,1,0"
                      input "7,1,3,7,5,1,0,3,4"))
