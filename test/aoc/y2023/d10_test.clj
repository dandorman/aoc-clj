(ns aoc.y2023.d10-test
  (:require [aoc.util :as u]
            [aoc.y2023.d10 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest is]]))

(def input (u/input 2023 10))

(deftest part-1-test
  (let [example1 (u/input 2023 10 "example1")
        example2 (u/input 2023 10 "example2")]
    (are [input output] (= output (part-1 input))
                        example1 4
                        example2 8
                        input 6690)))

(deftest part-2-test
  (let [example3 (u/input 2023 10 "example3")
        example4 (u/input 2023 10 "example4")
        example5 (u/input 2023 10 "example5")
        example6 (u/input 2023 10 "example6")]
    (are [input output] (= output (part-2 input))
                        example3 4
                        example4 4
                        example5 8
                        example6 10)))

(deftest ^:slow part-2-test-2
  (is (= 525 (part-2 input))))
