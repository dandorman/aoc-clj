(ns aoc.y2023.d19-test
  (:require [aoc.util :as u]
            [aoc.y2023.d19 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2023 19 "example"))

(def input (u/input 2023 19))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 19114
                      input 330820))

#_(deftest part-2-test
    (are [input output] (= output (part-2 input))
                        example-input 0
                        #_#_input 0))
