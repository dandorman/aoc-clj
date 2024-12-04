(ns aoc.y2024.d03-test
  (:require [aoc.util :as u]
            [aoc.y2024.d03 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def input (u/input 2024 3))

(deftest part-1-test
  (let [example-input (u/input 2024 3 "example1")]
    (are [input output] (= output (part-1 input))
                        example-input 161
                        input 175700056)))

(deftest part-2-test
  (let [example-input (u/input 2024 3 "example2")]
    (are [input output] (= output (part-2 input))
                        example-input 48
                        input 71668682)))
