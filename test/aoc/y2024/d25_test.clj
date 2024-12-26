(ns aoc.y2024.d25-test
  (:require [aoc.util :as u]
            [aoc.y2024.d25 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2024 25 "example"))

(def input (u/input 2024 25))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 3
                      #_#_input 0))

#_(deftest part-2-test
    (are [input output] (= output (part-2 input))
                        example-input 0
                        #_#_input 0))
